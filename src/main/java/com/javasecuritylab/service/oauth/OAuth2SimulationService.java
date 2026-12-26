package com.javasecuritylab.service.oauth;

import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.security.oauth.SimulatedAuthorizationServer;
import java.util.ArrayList;
import java.util.List;

/** Flux Authorization Code + PKCE simulé, sans réseau. */
public class OAuth2SimulationService {
    public record FlowStep(String from, String to, String message) { }

    public List<FlowStep> run(boolean consent, boolean stolenCode) {
        var server = new SimulatedAuthorizationServer();
        List<FlowStep> steps = new ArrayList<>();
        String state = server.randomValue();
        String verifier = server.randomValue();
        String challenge = server.challengeOf(verifier);
        steps.add(new FlowStep("Resource Owner", "Client", "« Connecter mon compte »"));
        steps.add(new FlowStep("Client", "Authorization Server",
                "Demande d'autorisation : scope=profile, state=" + cut(state) + ", code_challenge=" + cut(challenge)));
        steps.add(new FlowStep("Authorization Server", "Resource Owner", "Authentification et consentement"));
        if (!consent) {
            steps.add(new FlowStep("Authorization Server", "Client", "error=access_denied"));
            return steps;
        }
        String code = server.authorize(challenge);
        steps.add(new FlowStep("Authorization Server", "Client", "code=" + cut(code) + ", même state (vérifié)"));
        try {
            String presented = stolenCode ? server.randomValue() : verifier;
            steps.add(new FlowStep(stolenCode ? "Attaquant" : "Client", "Authorization Server",
                    "Échange du code avec code_verifier=" + cut(presented)));
            String accessToken = server.exchange(code, presented);
            steps.add(new FlowStep("Authorization Server", "Client", "access_token=" + cut(accessToken)));
            steps.add(new FlowStep("Client", "Resource Server", "GET /profile (Bearer)"));
            if (server.isActive(accessToken)) {
                steps.add(new FlowStep("Resource Server", "Client", "Profil autorisé par le scope"));
            }
        } catch (SecurityLabException e) {
            steps.add(new FlowStep("Authorization Server", "Attaquant", e.getMessage()));
        }
        return steps;
    }

    private static String cut(String value) { return value.substring(0, 8) + "…"; }
}
