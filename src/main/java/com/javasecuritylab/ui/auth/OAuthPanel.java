package com.javasecuritylab.ui.auth;

import com.javasecuritylab.controller.auth.OAuthController;
import com.javasecuritylab.service.oauth.OAuth2SimulationService.FlowStep;
import com.javasecuritylab.ui.component.LabPanel;
import com.javasecuritylab.ui.component.ResultTable;
import com.javasecuritylab.ui.component.StyledButton;
import com.javasecuritylab.ui.theme.DarkTheme;
import java.util.List;

public class OAuthPanel extends LabPanel implements OAuthController.View {
    private final StyledButton accept = new StyledButton("Autoriser", DarkTheme.GREEN);
    private final StyledButton deny = new StyledButton("Refuser", DarkTheme.RED);
    private final StyledButton stolen = new StyledButton("Intercepter le code", DarkTheme.PURPLE);
    private final ResultTable flow = new ResultTable(8, "De", "Vers", "Message");

    public OAuthPanel() {
        super("OAuth2 : Authorization Code + PKCE (simulation)", "Autorisation déléguée : le client agit pour "
                + "l'utilisateur sans connaître son mot de passe.");
        ResultTable roles = add(new ResultTable(4, "Acteur ou notion", "Rôle"));
        roles.setRows(List.of(
                new String[]{"Resource Owner / Client", "L'utilisateur / l'application qui demande l'accès"},
                new String[]{"Authorization / Resource Server", "Délivre les jetons / protège les données"},
                new String[]{"OAuth2 / OpenID Connect", "Autorisation / identité ajoutée (id_token)"},
                new String[]{"JWT", "Format de jeton signé, pas un protocole"}));
        buttons(accept, deny, stolen);
        add(flow);
    }

    @Override
    public void showSteps(List<FlowStep> steps) {
        flow.setRows(steps.stream().map(s -> new String[]{s.from(), s.to(), s.message()}).toList());
    }

    @Override public void onAccept(Runnable a) { accept.on(a); }
    @Override public void onDeny(Runnable a) { deny.on(a); }
    @Override public void onStolenCode(Runnable a) { stolen.on(a); }
}
