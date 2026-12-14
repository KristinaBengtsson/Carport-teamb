package controllers;

import entities.users.User;
import enums.UserType;
import io.javalin.http.Context;

// Fælles adgangstjek, som alle controllers kan bruge.
public class AccessController {

    // UserType... allowed (varargs) betyder at man kan give én eller flere roller med.
    public static boolean requireRole(Context ctx, UserType... allowed) {
        // Henter brugeren fra sessionen
        User user = ctx.sessionAttribute("user");

        // Login tjek: ikke logget ind -> til login-siden
        if (user == null) {
            ctx.redirect("/login.html");
            return false;
        }

        // hvis brugeren har en af de tilladte roller: returnerer true
        for (UserType type : allowed) {
            if (user.getUserType() == type) {
                return true;
            }
        }

        // Logget ind, men forkert rolle
        ctx.status(403).result("Du har ikke adgang.");
        return false;
    }
}