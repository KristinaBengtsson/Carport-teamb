package controllers;

import enums.UserType;
import exceptions.DatabaseException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import persistence.MaterialMapper;

public class AdminController {

    private final ConnectionPool connectionPool;
    private final MaterialMapper materialMapper;

    public AdminController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.materialMapper = new MaterialMapper(connectionPool);
    }

    public void setRoutes(JavalinConfig config) {
        config.routes.get("/admin-orders", ctx -> showAllOrdersToAdmin(ctx));
        config.routes.get("/admin/material-prices", ctx -> showMaterialPrices(ctx));


    }

    private void showAllOrdersToAdmin(Context ctx) {
        if (!AccessController.requireRole(ctx, UserType.ADMIN)) return;   // kun admin tilladt

        ctx.render("admin-orders.html");
    }

    private void showMaterialPrices(Context ctx) {
        if (!AccessController.requireRole(ctx, UserType.ADMIN)) return;

        // henter alle materialer fra MaterialMapper klassen
        try {
            ctx.attribute("materials", materialMapper.getAllMaterials());
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", "Kunne ikke hente materialer");
        }

        ctx.render("admin-material-prices.html");
    }



}
