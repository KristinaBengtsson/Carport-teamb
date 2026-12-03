package controllers;

import entities.users.User;
import exceptions.DatabaseException;
import exceptions.IllegalUserDataException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import persistence.ConnectionPool;
import services.UserService;

public class UserController {

    private final ConnectionPool connectionPool;
    private final UserService userService;

    public UserController(ConnectionPool connectionPool){
        this.connectionPool = connectionPool;
        userService = new UserService(connectionPool);
    }

public void setRoutes(JavalinConfig config){
    config.routes.get("/", ctx -> ctx.render("frontpage.html"));
    config.routes.get("/sign-up.html", ctx -> signupUser(ctx));
    config.routes.get("/login.html", ctx -> ctx.render("login.html"));


   }



   public void signupUser(Context ctx){
       String name = ctx.formParam("name");
       String email = ctx.formParam("email");
       String password = ctx.formParam("password");
       String phoneNumber = ctx.formParam("phonenumber");
       String address = ctx.formParam("address");

       try {
           User user = userService.createUser(name, email, password, phoneNumber, address);
           ctx.sessionAttribute("user", user);
           ctx.redirect("/frontpage.html");
       } catch (IllegalUserDataException e) {
           ctx.status(400);
           ctx.result(e.getMessage());
       } catch (DatabaseException e) {
           throw new RuntimeException(e);
       }


   }









}
