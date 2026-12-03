package controllers;

import entities.orders.Order;
import entities.users.Customer;
import entities.users.User;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import services.OrderService;

import java.util.List;

public class OrderController {

    private ConnectionPool connectionPool;
    private OrderService orderService;

    public OrderController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderService = orderService;
    }

    public void setRoutes(JavalinConfig config) {
        config.routes.get("/my-orders", this::showMyOrders);
    }

    public void showMyOrders(Context ctx) {

        // Hent brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        // Kontrollér om brugeren er logget ind
        if (user == null) {
            ctx.redirect("/login");
            return;
        }

        // Kun kunder skal kunne se kundens ordreoversigt
        if (!(user instanceof Customer customer)) {
            ctx.status(403).result("Du har ikke adgang.");
            return;
        }

        // Hent kundens ordrer
        List<Order> orders =
                orderService.getOrdersByCustomerId(customer.getUserId());

        // Send information til Thymeleaf
        ctx.attribute("orders", orders);
        ctx.attribute("customerName", customer.getName());

        // Vis siden
        ctx.render("my-orders.html");
    }
}