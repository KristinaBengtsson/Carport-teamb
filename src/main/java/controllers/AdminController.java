package controllers;

import enums.UserType;
import exceptions.DatabaseException;
import exceptions.IllegalUserDataException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import persistence.ConnectionPool;
import persistence.MaterialMapper;
import services.MaterialService;

public class AdminController {

    private final ConnectionPool connectionPool;
    private final MaterialMapper materialMapper;
    private MaterialService materialService;

    public AdminController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.materialMapper = new MaterialMapper(connectionPool);
        this.materialService = new MaterialService(connectionPool);
    }

    public void setRoutes(JavalinConfig config) {
        config.routes.get("/admin-orders", ctx -> showAllOrdersToAdmin(ctx));
        config.routes.get("/admin-material-prices", ctx -> showMaterialPrices(ctx));
        config.routes.post("/admin-material-prices/update", ctx -> updateMaterialPrice(ctx));


    }

    private void showAllOrdersToAdmin(Context ctx) {
        if (!AccessController.requireRole(ctx, UserType.ADMIN)) return;   // kun admin tilladt

        ctx.render("admin-orders.html");
    }

    private void showMaterialPrices(Context ctx) {
        if (!AccessController.requireRole(ctx, UserType.ADMIN)) return;

        // henter alle materialer gennem MaterialService klassen
        try {
            ctx.attribute("materials", materialService.getAllMaterials());
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", "Kunne ikke hente materialer");
        }

        ctx.render("admin-material-prices.html");
    }


    private void updateMaterialPrice(Context ctx) {
        if (!AccessController.requireRole(ctx, UserType.ADMIN)) return;

        try {
            materialService.updatePrice(ctx.formParam("materialId"), ctx.formParam("price"));
            ctx.attribute("message", "Prisen er gemt");
        } catch (IllegalUserDataException e) {
            ctx.attribute("errorMessage", e.getMessage());   // fx "Prisen skal være større end 0"
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", "Kunne ikke gemme prisen");
        }

        showMaterialPrices(ctx);   // vis siden igen med den nye pris + besked
    }



}
