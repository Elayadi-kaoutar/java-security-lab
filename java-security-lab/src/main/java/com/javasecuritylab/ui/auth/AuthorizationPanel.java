package com.javasecuritylab.ui.auth;

import com.javasecuritylab.controller.auth.AccessController;
import com.javasecuritylab.model.User;
import com.javasecuritylab.ui.component.LabPanel;
import com.javasecuritylab.ui.component.ResultTable;
import com.javasecuritylab.ui.component.StyledButton;
import com.javasecuritylab.ui.theme.DarkTheme;
import java.util.List;

public class AuthorizationPanel extends LabPanel implements AccessController.View {
    private final StyledButton profile = new StyledButton("Mon profil (USER)", DarkTheme.GREEN);
    private final StyledButton list = new StyledButton("Lister les comptes (ADMIN)", DarkTheme.PURPLE);
    private final StyledButton toggle = new StyledButton("Changer le rôle (ADMIN)", DarkTheme.PURPLE);
    private final ResultTable table = new ResultTable(8, "Id", "Utilisateur", "Rôle", "Empreinte BCrypt");

    public AuthorizationPanel() {
        super("Autorisation par rôles", "Authentification : qui êtes-vous ? Autorisation : qu'avez-vous le droit de faire ? "
                + "Connectez-vous avec un compte USER puis essayez une action ADMIN.");
        buttons(profile, list, toggle);
        add(table);
    }

    @Override public String selectedUsername() { return table.selectedValue(1); }

    @Override
    public void showUsers(List<User> users) {
        table.setRows(users.stream().map(u -> new String[]{
                String.valueOf(u.id()), u.username(), u.role().name(), u.passwordHash()}).toList());
    }

    @Override public void onProfile(Runnable a) { profile.on(a); }
    @Override public void onListUsers(Runnable a) { list.on(a); }
    @Override public void onToggleRole(Runnable a) { toggle.on(a); }
}
