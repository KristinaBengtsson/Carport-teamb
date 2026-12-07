package controllers;

import exceptions.DatabaseException;
import exceptions.IllegalUserDataException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.eclipse.jetty.http.HttpTester;
import persistence.ConnectionPool;
import services.OrderService;



public class OrderController {

    private final ConnectionPool connectionPool;
    private final OrderService orderService;

    public OrderController(ConnectionPool connectionPool){
        this.connectionPool = connectionPool;
        this.orderService = new OrderService(connectionPool);
    }


    public void setRoutes(JavalinConfig config){
        config.routes.get("/order-carport.html", ctx -> renderOrderCarport(ctx));
        config.routes.post("/order/add", ctx -> addOrder(ctx));
    }


    public void renderOrderCarport(Context ctx){
        ctx.render("order-carport.html");
    }

    private void addOrder(Context ctx) throws DatabaseException {
        int length = Integer.parseInt(ctx.formParam("length"));
        int width = Integer.parseInt(ctx.formParam("width"));
        int height = Integer.parseInt(ctx.formParam("height"));

        try {
            orderService.sizeValidation(length, width, height);
        }catch(IllegalUserDataException e){
            ctx.attribute("errorMessage", e.getMessage());
            ctx.render("order-carport.html");
        }
    }

}
