package com.javasecuritylab.controller.auth;

import com.javasecuritylab.controller.BackgroundTask;
import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.service.auth.AuthenticationService;
import java.util.Arrays;

public class LoginController {
    public interface View extends StatusView {
        String username();
        char[] password();
        void showToken(String token);
        void clearPassword();
        void onRegister(Runnable action);
        void onLogin(Runnable action);
        void onLogout(Runnable action);
    }

    public LoginController(View view, AuthenticationService service) {
        view.onRegister(() -> {
            String user = view.username();
            char[] password = view.password();
            BackgroundTask.run(view, () -> {
                try {
                    return service.register(user, password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }, role -> {
                view.clearPassword();
                view.showStatus(true, "Compte créé avec le rôle " + role);
            });
        });
        view.onLogin(() -> {
            String user = view.username();
            char[] password = view.password();
            BackgroundTask.run(view, () -> {
                try {
                    return service.login(user, password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }, token -> {
                view.clearPassword();
                view.showToken(token);
                view.showStatus(true, "Authentification réussie : JWT valable 15 minutes");
            });
        });
        view.onLogout(() -> {
            service.logout();
            view.showToken("");
            view.showStatus(true, "Déconnecté");
        });
    }
}
