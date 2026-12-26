package com.javasecuritylab.controller.auth;

import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.model.JwtValidation;
import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.service.auth.AuthenticationService;

public class JwtController {
    public interface View extends StatusView {
        String token();
        void showToken(String token);
        void showDecoded(JwtValidation validation);
        void onVerify(Runnable action);
        void onExpired(Runnable action);
        void onTamper(Runnable action);
    }

    public JwtController(View view, AuthenticationService service) {
        view.onVerify(() -> verify(view, service));
        view.onExpired(() -> {
            view.showToken(service.createExpiredToken());
            verify(view, service);
        });
        view.onTamper(() -> {
            try {
                view.showToken(service.tamper(view.token()));
                verify(view, service);
            } catch (SecurityLabException e) {
                view.showStatus(false, e.getMessage());
            }
        });
    }

    private void verify(View view, AuthenticationService service) {
        JwtValidation result = service.verify(view.token());
        view.showDecoded(result);
        view.showStatus(result.isValid(), "Résultat : " + result.status());
    }
}
