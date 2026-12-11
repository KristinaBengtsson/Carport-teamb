package controllers;

import entities.orders.Order;
import entities.users.*;
import enums.UserType;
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
        config.routes.get("/order-carport.html", ctx -> renderOrderCarport(ctx));
        config.routes.post("/order/add", ctx -> addOrder(ctx));

        //US4: se mine ordrer
        config.routes.get("/my-orders", ctx -> showMyOrders(ctx));
        config.routes.get("/my-orders/{id}", ctx -> showOrder(ctx));

        //US7: tage ordre og se kundens oplysninger
        config.routes.get("/seller-orders/{id}", ctx -> showSellerOrder(ctx));
        config.routes.post("/seller-orders/{id}/takeOrder", ctx -> takeOrder(ctx));

        //US6: Sælgerens ordreoversigt
        config.routes.get("/seller/orders", ctx -> showAllOrders(ctx));

        //US11: annullere ordre
        config.routes.post("/my-orders/{id}/cancel", ctx -> cancelOrder(ctx));
    }

    // ---- US1 : bestil carport ----

    //Viser bestillingsformularen
    public void renderOrderCarport(Context ctx){
        ctx.render("order-carport.html");
    }

    private void addOrder(Context ctx) throws DatabaseException {
        //Henter brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        //Kontrollér om brugeren er logget ind
        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        //Kontrollerer, at brugeren er en kunde
        if (!(user instanceof Customer customer)) {
            ctx.status(403).result("Du har ikke adgang.");
            return;
        }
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

        //Henter brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        //Kontrollér om brugeren er logget ind
        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        //Kontrollerer, at brugeren er en kunde
        if (!(user instanceof Customer customer)) {
            ctx.status(403).result("Du har ikke adgang.");
            return;
        }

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

        //Henter brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        //Kontrollér om brugeren er logget ind
        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        //Kontrollerer, at brugeren er en kunde
        if (!(user instanceof Customer customer)) {
            ctx.status(403).result("Du har ikke adgang.");
            return;
        }

        int orderId;

        //Henter ordre-ID'et fra URL'en og forsøger at omdanne det til et tal
        try{  orderId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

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
        // Henter brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        // Kontrollér om brugeren er logget ind
        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        // Kontrollerer, at brugeren er sælger eller admin (Admin extends Seller)
        if (!(user instanceof Seller seller)) {
            ctx.status(403).result("Du har ikke adgang.");
            return;
        }

        int orderId;

        // Henter ordre-ID'et fra URL'en og forsøger at omdanne det til et tal
        try {
            orderId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        // Henter ordren ud fra id'et - sælger og admin må se alle ordrer
        Order order = orderService.getOrderById(orderId);

        if (order == null) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        // Sender ordren og sælgerens navn videre til HTML-siden
        ctx.attribute("order", order);
        ctx.attribute("sellerName", seller.getName());

        ctx.render("seller-order.html");
    }

    
    private void takeOrder(Context ctx) throws DatabaseException {
        // Henter brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        // Kontrollér om brugeren er logget ind
        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        // Kun sælgere må tage ordrer - admin tildeler sælgere på sin egen side
        if (!(user instanceof Seller seller) || user.getUserType() != UserType.SELLER) {
            ctx.status(403).result("Kun sælgere kan tage ordrer.");
            return;
        }

        int orderId;

        // Henter ordre-ID'et fra URL'en og forsøger at omdanne det til et tal
        try {
            orderId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        try {
            // Sælgerens id kommer fra sessionen - aldrig fra formularen
            boolean taken = orderService.takeOrder(orderId, seller.getUserId());
            if (taken) {
                // Succes: redirect, så et refresh ikke sender formularen igen
                ctx.redirect("/seller-orders/" + orderId);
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

    // ---- US6: Sælgerens ordreoversigt ----

    public void showAllOrders(Context ctx) throws DatabaseException {

        // Henter brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        //Kontrollér om brugeren er logget ind
        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        // Kun sælgere må se denne side
        if (!(user instanceof Seller seller) || user.getUserType() != UserType.SELLER) {
            ctx.status(403).result("Du har ikke adgang.");
            return;
        }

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

    // ---- US11: annullere ordre ----
    private void cancelOrder(Context ctx) throws DatabaseException {

        // Henter brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        // Kontrollér om brugeren er logget ind
        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        // Kun kunder må annullere ordrer
        if (!(user instanceof Customer customer)) {
            ctx.status(403).result("Du har ikke adgang.");
            return;
        }

        // Henter ordre-ID'et fra URL'en
        int orderId;

        try {
            orderId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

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

}
