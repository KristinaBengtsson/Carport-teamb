package controllers;

import enums.UserType;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import persistence.ConnectionPool;

public class AdminController {

    private final ConnectionPool connectionPool;

    public AdminController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public void setRoutes(JavalinConfig config) {
        config.routes.get("/admin-orders", ctx -> showAllOrdersToAdmin(ctx));
    }

    private void showAllOrdersToAdmin(Context ctx) {
        if (!AccessController.requireRole(ctx, UserType.ADMIN)) return;   // kun admin tilladt

        ctx.render("admin-orders.html");
    }
}
