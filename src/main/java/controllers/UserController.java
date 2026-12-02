package controllers;

import io.javalin.config.JavalinConfig;
import persistence.ConnectionPool;

public class UserController {

    private final ConnectionPool connectionPool;

    public UserController(ConnectionPool connectionPool){
        this.connectionPool = connectionPool;
    }

public void setRoutes(JavalinConfig config){
    config.routes.get("/", ctx -> ctx.render("frontpage.html"));


   }









}
