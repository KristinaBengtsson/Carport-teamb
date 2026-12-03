package controllers;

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
    }


    public void renderOrderCarport(Context ctx){
        ctx.render("order-carport.html");
    }

}
