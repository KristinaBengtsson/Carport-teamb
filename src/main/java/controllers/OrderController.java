package controllers;

import entities.orders.Order;
import entities.orders.PartsList;
import entities.users.*;
import enums.UserType;
import enums.OrderStatus;
import exceptions.DatabaseException;
import exceptions.IllegalUserDataException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import persistence.OrderMapper;
import services.OrderService;
import java.util.List;

public class OrderController {

    private final ConnectionPool connectionPool;
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderService = new OrderService(connectionPool);
        this.orderMapper = new OrderMapper(connectionPool);
    }

    public void setRoutes(JavalinConfig config){
        //US1: bestil carport
        config.routes.get("/order-carport", ctx -> renderOrderCarport(ctx));
        config.routes.post("/order/add", ctx -> addOrder(ctx));

        //US4: se mine ordrer
        config.routes.get("/my-orders", ctx -> showMyOrders(ctx));
        config.routes.get("/my-orders/{id}", ctx -> showOrder(ctx));

        //US7: tage ordre og se kundens oplysninger
        config.routes.get("/seller-orders/{id}", ctx -> showSellerOrder(ctx));
        config.routes.post("/seller-orders/{id}/takeOrder", ctx -> takeOrder(ctx));

        //US9: send tilbud
        config.routes.post("/seller-orders/{id}/sendOffer", ctx -> sendOffer(ctx));

        //US10: accepter / afvis tilbud
        config.routes.post("/my-orders/{id}/accept", ctx -> acceptOffer(ctx));
        config.routes.post("/my-orders/{id}/reject", ctx -> rejectOffer(ctx));
        config.routes.post("/my-orders/{id}/pay", ctx -> payOrder(ctx));

        //US6: Sælgerens ordreoversigt
        config.routes.get("/seller/orders", ctx -> showAllOrders(ctx));

        //US11: annullere ordre
        config.routes.post("/my-orders/{id}/cancel", ctx -> cancelOrder(ctx));

        //US13: se stykliste efter betaling
        config.routes.get("/my-orders/{id}/materials-list", ctx -> showMaterialsList(ctx));

        //US8: justere salgspris
        config.routes.post("/seller-orders/{id}/price", ctx -> updateSalesPrice(ctx));
    }

    // ---- US1 : bestil carport ----

    //Viser bestillingsformularen
    public void renderOrderCarport(Context ctx){
        if (!AccessController.requireRole(ctx, UserType.CUSTOMER)) return;
        ctx.render("order-carport.html");
    }

    private void addOrder(Context ctx) throws DatabaseException {
        // henter bruger fra session, tjekker om bruger er  logget ind og om det er en kunde
        if (!AccessController.requireRole(ctx, UserType.CUSTOMER)) return;

        // requireRole har allerede tjekket rollen, så sessionen indeholder en Customer.
        Customer customer = ctx.sessionAttribute("user");

        try {
            //Henter målene fra formularen og laver dem om til tal
            int length = Integer.parseInt(ctx.formParam("length"));
            int width = Integer.parseInt(ctx.formParam("width"));
            int height = Integer.parseInt(ctx.formParam("height"));

            //Tjekker at målene ligger inden for grænserne
            orderService.sizeValidation(length, width, height);
            //Gemmer carporten og orderen i databasen
            Order order = orderService.createOrder(length, width, height, customer);
            //Sender orderen videre til bekræftelsessiden
            ctx.attribute("order", order);
            ctx.render("order-confirmation.html");
        } catch (IllegalUserDataException e) {
            //Målene er uden for grænserne. Fejlbeskeden vises på formularen
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("order-carport.html");
        } catch (DatabaseException e) {
            //Noget gik galt i databasen. Fejlbeskeden vises på formularen
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("order-carport.html");
        } catch (NumberFormatException e) {
            //Et felt er tomt så det kan ikke laves om til et tal, fejlbeskedn vises på formularen
            ctx.attribute("errorMessage", "Et felt mangler, udfyld venligst længde, bredde og højde");
            ctx.render("order-carport.html");
        }
    }

    // ---- US4: se mine ordrer ----
    public void showMyOrders(Context ctx) throws DatabaseException {

        if (!AccessController.requireRole(ctx, UserType.CUSTOMER)) return;

        Customer customer = ctx.sessionAttribute("user");

        //Henter kun ordrer, der tilhører den indloggede kunde
        List<Order> orders =
                orderService.getOrdersByCustomerId(customer.getUserId());

        //Sender ordrelisten og kundens oplysninger videre til HTML-siden
        ctx.attribute("orders", orders);
        ctx.attribute("customerName", customer.getName());
        ctx.attribute("customerEmail", customer.getEmail());
        ctx.attribute("customerPhone", customer.getPhoneNumber());
        ctx.attribute("customerAddress", customer.getAddress());

        ctx.render("my-orders.html");
    }

    public void showOrder(Context ctx) throws DatabaseException {

        if (!AccessController.requireRole(ctx, UserType.CUSTOMER)) return;

        Customer customer = ctx.sessionAttribute("user");


        // bruger hjælpemetoden til at parse order-id'et
        Integer orderId = parseOrderId(ctx);
        if (orderId == null) return;

        //Henter ordren, men kun hvis den tilhører den indloggede kunde
        Order order = orderService.getOrderByIdAndCustomerId(
                orderId, customer.getUserId()
        );

        if (order == null) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        //Sender ordren og kundens navn videre til HTML-siden
        ctx.attribute("order", order);
        ctx.attribute("customerName", customer.getName());

        ctx.render("order.html");
    }


    // ---- US7: tage ordre og se kundens oplysninger ----
    private void showSellerOrder (Context ctx) throws DatabaseException {
        if (!AccessController.requireRole(ctx, UserType.SELLER, UserType.ADMIN)) return;

        User user = ctx.sessionAttribute("user");

        // bruger hjælpemetoden til at parse order-id'et
        Integer orderId = parseOrderId(ctx);
        if (orderId == null) return;

        // Henter ordren ud fra id'et - sælger og admin må se alle ordrer
        Order order = orderService.getOrderById(orderId);

        if (order == null) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        // Henter styklisten til den pågældende carport
        PartsList partsList = orderService.getPartsList(
                order.getCarport().getCarportId()
        );

        // US-8: Beregn tal til prisoversigten
        double costPrice = order.getCostPrice() > 0 ? order.getCostPrice() : partsList.getTotalPrice();
        double currentSalesPrice = order.getTotalPrice() != null ? order.getTotalPrice() : 0.0;
        double profit = currentSalesPrice - costPrice;
        double marginPercent = orderService.calculateMarginPercent(costPrice, currentSalesPrice);
        double minPrice = orderService.calculateMinSalesPrice(costPrice);
        double maxPrice = orderService.calculateMaxSalesPrice(costPrice);

        boolean canEditPrice = orderService.canEditPrice(order, user);
        boolean canSendOffer = order.getStatus() == OrderStatus.PROCESSING
                && order.getSeller() != null
                && order.getSeller().getUserId() == user.getUserId();

        ctx.attribute("order", order);
        ctx.attribute("partsList", partsList);
        ctx.attribute("sellerName", user.getName());
        ctx.attribute("costPrice", costPrice);
        ctx.attribute("profit", profit);
        ctx.attribute("marginPercent", marginPercent);
        ctx.attribute("minPrice", minPrice);
        ctx.attribute("maxPrice", maxPrice);
        ctx.attribute("canEditPrice", canEditPrice);
        ctx.attribute("canSendOffer", canSendOffer);

        ctx.render("seller-order.html");
    }

    
    private void takeOrder(Context ctx) throws DatabaseException {
        if (!AccessController.requireRole(ctx, UserType.SELLER)) return;

        Seller seller = ctx.sessionAttribute("user");

        // bruger hjælpemetoden til at parse order-id'et
        Integer orderId = parseOrderId(ctx);
        if (orderId == null) return;

        try {
            // Sælgerens id kommer fra sessionen - aldrig fra formularen
            boolean taken = orderService.takeOrder(orderId, seller.getUserId());
            if (taken) {
                // Ordren er overtaget. Send sælgeren tilbage til oversigten.
                ctx.redirect("/seller/orders");
                return;
            }
            // Allerede taget af en anden sælger
            ctx.attribute("errorMessage", "Ordren er allerede taget af en anden sælger.");

        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
        }

        // Viser ordresiden igen - errorMessage følger med, fordi det er samme request.
        // Findes ordren ikke, viser showSellerOrder selv "Ordren blev ikke fundet"
        showSellerOrder(ctx);
    }

    // --- US9: send tilbud ---
    private void sendOffer(Context ctx) throws DatabaseException {
        if(!AccessController.requireRole(ctx,UserType.SELLER)) return;
        Seller seller = ctx.sessionAttribute("user");

        Integer orderId = parseOrderId(ctx);
        if (orderId == null) return;

        try {
            //Henter pris og note fra sælgerens formular
            double salesPrice = Double.parseDouble(ctx.formParam("salesPrice"));
            String sellerNote = ctx.formParam("sellerNote");

            //Sælgerens id kommer fra sessionen
            boolean sent = orderService.sendOffer(orderId, seller.getUserId(), salesPrice, sellerNote);
            if(sent){
                ctx.redirect("/seller/orders");
                return;
            }
            ctx.attribute("errorMessage", "Tilbuddet kunne ikke sendes, da orderen muligvis ikke er tildelt dig.");
        }catch (NumberFormatException e){
            ctx.attribute("errorMessage", "Skriv en salgpris som et tal");
        }catch (IllegalUserDataException e){
            ctx.attribute("errorMessage", e.getMessage());
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
        }
        //Viser ordresiden igen med en fejbesked
        showSellerOrder(ctx);

    }

    // *** US8: justere salgspris ***
    private void updateSalesPrice(Context ctx) throws DatabaseException {
        if (!AccessController.requireRole(ctx, UserType.SELLER, UserType.ADMIN)) return;
        User user = ctx.sessionAttribute("user");

        Integer orderId = parseOrderId(ctx);
        if (orderId == null) return;

        try {
            String rawPrice = ctx.formParam("salesPrice");
            if (rawPrice == null || rawPrice.isBlank()) {
                throw new NumberFormatException("Tom pris");
            }
            double salesPrice = Double.parseDouble(rawPrice.trim().replace(",", "."));
            boolean updated = orderService.updateSalesPrice(orderId, user, salesPrice);
            if (updated) {
                ctx.attribute("successMessage", "Salgsprisen er opdateret.");
            } else {
                ctx.attribute("errorMessage", "Ordren blev ikke fundet eller kan ikke ændres.");
            }
        } catch (NumberFormatException e) {
            ctx.attribute("errorMessage", "Skriv en salgspris som et tal.");
        } catch (IllegalUserDataException e) {
            ctx.attribute("errorMessage", e.getMessage());
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
        }

        showSellerOrder(ctx);
    }

    // --- US10: accepter / afvis tilbud ---
    private void acceptOffer(Context ctx) throws DatabaseException {
        if (!AccessController.requireRole(ctx, UserType.CUSTOMER)) return;

        Customer customer = ctx.sessionAttribute("user");

        Integer orderId = parseOrderId(ctx);
        if(orderId == null) return;

        try{
            //Kundnes id kommer fra sesssionen
            boolean accepted = orderService.acceptOffer(orderId, customer.getUserId());
            if (accepted) {
                ctx.redirect("/my-orders/" + orderId);
                return;
            }
            ctx.attribute("errorMessage", "Tilbuddet kunne ikke accepteres.");
        }catch (IllegalUserDataException e){
            ctx.attribute("errorMessage", e.getMessage());
        }catch (DatabaseException e){
            ctx.attribute("errorMessage", e.getMessage());
        }

        //Viser ordresiden igen med fejlbeskeden
        showOrder(ctx);
    }

    private void rejectOffer(Context ctx) throws DatabaseException{
        if (!AccessController.requireRole(ctx, UserType.CUSTOMER))return;

        Customer customer = ctx.sessionAttribute("user");

        Integer orderId = parseOrderId(ctx);
        if(orderId == null) return;

        try{
            boolean rejected = orderService.rejectOffer(orderId, customer.getUserId());
            if (rejected){
                //Ordren er nu CANCELLED og skjult for kundenm så vi viser "Mine ordrer" med en besked
                ctx.attribute("successMessage", "Tilbuddet er afvist. Du er velkommen til at bestille en ny carport.");
                showMyOrders(ctx);
                return;
            }
            ctx.attribute("errorMessage", "Tilbuddet kunne ikke afvises.");
        }catch(IllegalUserDataException e){
            ctx.attribute("errorMessage", e.getMessage());
        }catch (DatabaseException e){
            ctx.attribute("errorMessage", e.getMessage());
        }
        showOrder(ctx);
    }

    // --- US 10: Betal ---
    private void payOrder(Context ctx) throws DatabaseException{
        if(!AccessController.requireRole(ctx, UserType.CUSTOMER)) return;
        Customer customer = ctx.sessionAttribute("user");
        Integer orderId = parseOrderId(ctx);
        if(orderId == null) return;

        try{
            boolean paid = orderService.payOrder(orderId, customer.getUserId());
            if(paid){
                ctx.redirect("/my-orders/" + orderId);
                return;
            }
            ctx.attribute("errorMessage", "Betalingen kunne ikke gennemføres.");
        }catch (IllegalUserDataException e){
            ctx.attribute("errorMessage", e.getMessage());
        }catch (DatabaseException e){
            ctx.attribute("errorMessage", e.getMessage());
        }
        showOrder(ctx);
    }


    // ---- US6: Sælgerens ordreoversigt ----

    public void showAllOrders(Context ctx) throws DatabaseException {

       if (!AccessController.requireRole(ctx, UserType.SELLER)) return;

       Seller seller = ctx.sessionAttribute("user");

        // Henter sælgerens egne ordrer
        List<Order> myOrders =
                orderService.getOrdersBySellerId(seller.getUserId());

        // Henter ordrer, som endnu ikke har en sælger
        List<Order> unassignedOrders =
                orderService.getUnassignedOrders();

        // Sender oplysningerne videre til HTML-siden
        ctx.attribute("sellerName", seller.getName());
        ctx.attribute("myOrders", myOrders);
        ctx.attribute("unassignedOrders", unassignedOrders);

        ctx.render("seller.html");
    }




    // Fælles ny hjælpemetode - som bruges i flere metoder
    // Returnerer ordre-id'et fra URL'en, eller null hvis det ikke er et tal (og sætter så 404).
    private Integer parseOrderId(Context ctx){
        // Henter ordre-ID'et fra URL'en og forsøger at omdanne det til et tal
        try {
           return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return null;
        }
    }

    // ---- US11: annullere ordre ----
    private void cancelOrder(Context ctx) throws DatabaseException {

        if (!AccessController.requireRole(ctx, UserType.CUSTOMER)) return;

        Customer customer = ctx.sessionAttribute("user");

        // Henter ordre-ID'et fra URL'en
        Integer orderId = parseOrderId(ctx);
        if (orderId == null) return;

        // Finder kun ordren, hvis den tilhører kunden
        Order order = orderService.getOrderByIdAndCustomerId(
                orderId, customer.getUserId()
        );

        if (order == null) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        // Forsøger at annullere ordren
        boolean cancelled = orderService.cancelOrder(orderId, customer.getUserId());

        if (!cancelled) {
            ctx.status(400).result("Ordren kunne ikke annulleres.");
            return;
        }

        ctx.redirect("/my-orders/" + orderId);
    }

    // ---- US13: Se stykliste efter betaling ----
    public void showMaterialsList(Context ctx) throws DatabaseException {

        if (!AccessController.requireRole(ctx, UserType.CUSTOMER)) return;
        Customer customer = ctx.sessionAttribute("user");

        // Henter ordre-ID fra URL'en
        Integer orderId = parseOrderId(ctx);
        if (orderId == null) return;

        Order order = orderService.getOrderByIdAndCustomerId(
                orderId, customer.getUserId()
        );

        if (order == null) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        // Kontrollerer, at ordren er betalt
        if (!order.getIsPaid()) {
            ctx.status(403).contentType("text/plain; charset=UTF-8").result("Styklisten er først tilgængelig efter betaling.");
            return;
        }

        // Henter styklisten til carporten
        PartsList partsList = orderService.getPartsList(
                order.getCarport().getCarportId()
        );

        // Sender oplysningerne videre til HTML-siden
        ctx.attribute("order", order);
        ctx.attribute("partsList", partsList);
        ctx.attribute("customerName", customer.getName());

        ctx.render("materials-list.html");
    }

}
