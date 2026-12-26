package com.javasecuritylab.service.auth;

import com.javasecuritylab.model.JwtValidation;
import com.javasecuritylab.model.Role;
import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.model.User;
import com.javasecuritylab.repository.UserRepository;
import com.javasecuritylab.security.jwt.JwtProvider;
import com.javasecuritylab.security.password.PasswordHasher;
import java.time.Duration;
import java.util.UUID;

/** Inscription, connexion et jetons. */
public class AuthenticationService {
    private final UserRepository users;
    private final PasswordHasher hasher;
    private final JwtProvider jwt;
    private final SessionContext session;
    private final String dummyHash;

    public AuthenticationService(UserRepository users, PasswordHasher hasher, JwtProvider jwt, SessionContext session) {
        this.users = users;
        this.hasher = hasher;
        this.jwt = jwt;
        this.session = session;
        // Empreinte factice : même temps de réponse si l'utilisateur n'existe pas.
        this.dummyHash = hasher.hash(UUID.randomUUID().toString().toCharArray());
    }

    /** Le tout premier compte créé devient ADMIN. */
    public synchronized Role register(String username, char[] password) {
        if (!username.matches("[A-Za-z0-9_.-]{3,30}")) {
            throw new SecurityLabException("Nom d'utilisateur : 3 à 30 lettres, chiffres, _ . -");
        }
        if (password.length < 8) throw new SecurityLabException("Mot de passe : 8 caractères minimum");
        if (users.findByUsername(username).isPresent()) {
            throw new SecurityLabException("Ce nom d'utilisateur est déjà pris");
        }
        Role role = users.findAll().isEmpty() ? Role.ADMIN : Role.USER;
        users.save(username, hasher.hash(password), role);
        return role;
    }

    public String login(String username, char[] password) {
        User user = users.findByUsername(username).orElse(null);
        boolean valid = hasher.verify(password, user == null ? dummyHash : user.passwordHash());
        if (user == null || !valid) throw new SecurityLabException("Identifiants invalides");
        String token = jwt.create(user.username(), user.role(), Duration.ofMinutes(15));
        session.open(token);
        return token;
    }

    public void logout() { session.close(); }

    public JwtValidation verify(String token) { return jwt.validate(token); }

    /** Jeton déjà expiré, pour la démonstration. */
    public String createExpiredToken() {
        return jwt.create("demo", Role.USER, Duration.ofSeconds(-60));
    }

    /** Remplace le rôle dans le payload sans recalculer la signature. */
    public String tamper(String token) {
        JwtValidation v = jwt.validate(token);
        if (v.status() == JwtValidation.Status.MALFORMED) throw new SecurityLabException("Jeton absent ou mal formé");
        String forged = v.payload().contains("\"USER\"")
                ? v.payload().replace("\"USER\"", "\"ADMIN\"") : v.payload().replace("\"ADMIN\"", "\"USER\"");
        String[] parts = token.trim().split("\\.");
        String payload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(forged.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return parts[0] + "." + payload + "." + parts[2];
    }
}
