package controllers;

import entities.orders.Order;
import entities.users.Customer;
import entities.users.User;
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

    public void setRoutes(JavalinConfig config) {
        config.routes.get("/my-orders", this::showMyOrders);
        config.routes.get("/my-orders/{id}", this::showOrder);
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

    public void showOrder(Context ctx) {

        User user = ctx.sessionAttribute("user");

        if (user == null) {
            ctx.redirect("/login");
            return;
        }

        if (!(user instanceof Customer customer)) {
            ctx.status(403).result("Du har ikke adgang.");
            return;
        }

        int orderId;

        try {
            orderId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        Order order = orderService.getOrderByIdAndCustomerId(
                orderId, customer.getUserId()
        );

        if (order == null) {
            ctx.status(404).result("Ordren blev ikke fundet.");
            return;
        }

        ctx.attribute("order", order);
        ctx.attribute("customerName", customer.getName());

        ctx.render("order.html");
    }
}
