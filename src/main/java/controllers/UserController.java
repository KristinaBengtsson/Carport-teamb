package controllers;

import entities.users.User;
import enums.UserType;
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
    config.routes.get("/frontpage", ctx -> ctx.render("frontpage.html"));

    // US-2:
    config.routes.get("/sign-up", ctx -> ctx.render("sign-up.html"));
    config.routes.post("/sign-up", ctx -> signupUser(ctx));

    // US-3: log ind og ud
    config.routes.get("/login", ctx -> ctx.render("login.html"));
    config.routes.post("/login", ctx -> login(ctx));
    config.routes.get("/logout", ctx -> logout(ctx));

    // start sider for customer & admin efter login
    // Der findes en route i OrderController: ("/my-orders")
    // config.routes.get("/my-orders", ctx -> ctx.render("my-orders.html"));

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
           ctx.redirect("/my-orders");
       } catch (IllegalUserDataException | DatabaseException e) {
           ctx.attribute("message", e.getMessage());
           ctx.render("sign-up.html");
       }

   }

    public void login(Context ctx) {
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");

        try {
            User user = userService.login(email, password);
            ctx.sessionAttribute("user", user);

            switch (user.getUserType()) {
                case CUSTOMER -> ctx.redirect("/my-orders");
                case SELLER -> ctx.redirect("/seller/orders");
                case ADMIN -> ctx.redirect("/admin-orders");
            }
        } catch (IllegalUserDataException | DatabaseException e) {
            ctx.attribute("message", e.getMessage());
            ctx.render("login.html");
        }
    }


    public void logout(Context ctx){
        // Afslutter hele sessionen, så intet fra brugeren er tilbage (også session-id'et)
        ctx.req().getSession().invalidate();
        ctx.redirect("/frontpage");
    }



}
