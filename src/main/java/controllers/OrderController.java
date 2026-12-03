package controllers;

import exceptions.DatabaseException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import persistence.ConnectionPool;



public class OrderController {

    private final ConnectionPool connectionPool;

    public OrderController(ConnectionPool connectionPool){
        this.connectionPool = connectionPool;
    }

    public void setRoutes(JavalinConfig config){
        config.routes.get("/order-carport.html", ctx -> renderOrderCarport(ctx));
        config.routes.post("/order/add", ctx -> addOrder(ctx));
    }


    public void renderOrderCarport(Context ctx){
        ctx.render("order-carport.html");
    }

    private void addOrder(Context ctx) throws DatabaseException {
        int width = Integer.parseInt(ctx.formParam("width"));
        int length = Integer.parseInt(ctx.formParam("length"));
        int height = Integer.parseInt(ctx.formParam("height"));

    }

}
