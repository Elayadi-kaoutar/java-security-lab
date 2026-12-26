package com.javasecuritylab.controller.auth;

import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.service.oauth.OAuth2SimulationService;
import com.javasecuritylab.service.oauth.OAuth2SimulationService.FlowStep;
import java.util.List;

public class OAuthController {
    public interface View extends StatusView {
        void showSteps(List<FlowStep> steps);
        void onAccept(Runnable action);
        void onDeny(Runnable action);
        void onStolenCode(Runnable action);
    }

    public OAuthController(View view, OAuth2SimulationService service) {
        view.onAccept(() -> {
            view.showSteps(service.run(true, false));
            view.showStatus(true, "Flux terminé : le client n'a jamais vu le mot de passe");
        });
        view.onDeny(() -> {
            view.showSteps(service.run(false, false));
            view.showStatus(false, "Consentement refusé : aucun jeton");
        });
        view.onStolenCode(() -> {
            view.showSteps(service.run(true, true));
            view.showStatus(false, "Code intercepté inutilisable grâce à PKCE");
        });
    }
}
