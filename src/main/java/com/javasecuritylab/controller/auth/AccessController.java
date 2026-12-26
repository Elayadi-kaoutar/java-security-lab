package com.javasecuritylab.controller.auth;

import com.javasecuritylab.controller.BackgroundTask;
import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.model.User;
import com.javasecuritylab.service.auth.AuthorizationService;
import java.util.List;

public class AccessController {
    public interface View extends StatusView {
        String selectedUsername();
        void showUsers(List<User> users);
        void onProfile(Runnable action);
        void onListUsers(Runnable action);
        void onToggleRole(Runnable action);
    }

    public AccessController(View view, AuthorizationService service) {
        view.onProfile(() -> BackgroundTask.run(view, service::viewProfile, user -> {
            view.showUsers(List.of(user));
            view.showStatus(true, "Profil autorisé (USER et ADMIN)");
        }));
        view.onListUsers(() -> {
            view.showUsers(List.of());
            BackgroundTask.run(view, service::listUsers, users -> {
                view.showUsers(users);
                view.showStatus(true, "Accès ADMIN autorisé");
            });
        });
        view.onToggleRole(() -> {
            String name = view.selectedUsername();
            BackgroundTask.run(view, () -> {
                service.toggleRole(name);
                return service.listUsers();
            }, users -> {
                view.showUsers(users);
                view.showStatus(true, "Rôle modifié");
            });
        });
    }
}
