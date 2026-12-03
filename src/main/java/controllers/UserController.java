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
    config.routes.get("/signup", ctx -> ctx.render("sign-up.html"));
    config.routes.get("/login", ctx -> ctx.render("login.html"));


   }









}
