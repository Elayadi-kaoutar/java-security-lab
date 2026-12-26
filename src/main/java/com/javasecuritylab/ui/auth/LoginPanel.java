package com.javasecuritylab.ui.auth;

import com.javasecuritylab.controller.auth.JwtController;
import com.javasecuritylab.controller.auth.LoginController;
import com.javasecuritylab.model.JwtValidation;
import com.javasecuritylab.ui.component.LabPanel;
import com.javasecuritylab.ui.component.StyledButton;
import com.javasecuritylab.ui.theme.DarkTheme;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class LoginPanel extends LabPanel implements LoginController.View, JwtController.View {
    private final StyledButton register = new StyledButton("S'inscrire", DarkTheme.PURPLE);
    private final StyledButton login = new StyledButton("Se connecter", DarkTheme.GREEN);
    private final StyledButton logout = new StyledButton("Se déconnecter", DarkTheme.FIELD);
    private final StyledButton verify = new StyledButton("Vérifier le token", DarkTheme.GREEN);
    private final StyledButton expired = new StyledButton("Tester un token expiré", DarkTheme.PURPLE);
    private final StyledButton tamper = new StyledButton("Falsifier le rôle", DarkTheme.RED);
    private final JTextField username;
    private final JPasswordField password;
    private final JTextArea token, header, payload, signature;

    public LoginPanel() {
        super("Authentification et JWT", "Le premier compte créé est ADMIN, les suivants sont USER. "
                + "Les mots de passe sont stockés sous forme BCrypt.");
        username = field("Nom d'utilisateur");
        password = passwordField("Mot de passe (8 caractères minimum)");
        buttons(register, login, logout);
        token = area("JWT (modifiable)", 3, true);
        buttons(verify, expired, tamper);
        header = area("Header", 1, false);
        payload = area("Payload (lisible par tous : aucun secret)", 2, false);
        signature = area("Signature HMAC-SHA256", 1, false);
    }

    @Override public String username() { return username.getText().trim(); }
    @Override public char[] password() { return password.getPassword(); }
    @Override public void clearPassword() { password.setText(""); }
    @Override public String token() { return token.getText(); }

    @Override
    public void showToken(String value) {
        token.setText(value);
        header.setText("");
        payload.setText("");
        signature.setText("");
    }

    @Override
    public void showDecoded(JwtValidation v) {
        header.setText(v.header());
        payload.setText(v.payload());
        signature.setText(v.signature());
    }

    @Override public void onRegister(Runnable a) { register.on(a); }
    @Override public void onLogin(Runnable a) { login.on(a); password.addActionListener(e -> a.run()); }
    @Override public void onLogout(Runnable a) { logout.on(a); }
    @Override public void onVerify(Runnable a) { verify.on(a); }
    @Override public void onExpired(Runnable a) { expired.on(a); }
    @Override public void onTamper(Runnable a) { tamper.on(a); }
}
