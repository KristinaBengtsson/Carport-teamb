package controllers;

import entities.orders.Order;
import entities.users.Customer;
import entities.users.User;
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
    }

    // ---- US1 : bestil carport ----
    public void renderOrderCarport(Context ctx){
        ctx.render("order-carport.html");
    }

    private void addOrder(Context ctx) throws DatabaseException {
        int length = Integer.parseInt(ctx.formParam("length"));
        int width = Integer.parseInt(ctx.formParam("width"));
        int height = Integer.parseInt(ctx.formParam("height"));
        try {
            orderService.sizeValidation(length, width, height);
        } catch (IllegalUserDataException e) {
            ctx.attribute("errorMessage", e.getMessage());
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
}
