package com.javasecuritylab.service.auth;

import com.javasecuritylab.model.JwtValidation;
import com.javasecuritylab.model.Permission;
import com.javasecuritylab.model.Role;
import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.model.User;
import com.javasecuritylab.repository.UserRepository;
import com.javasecuritylab.security.jwt.JwtProvider;
import java.util.List;

/** Contrôle d'accès appliqué côté service : masquer un bouton ne suffit pas. */
public class AuthorizationService {
    private final UserRepository users;
    private final JwtProvider jwt;
    private final SessionContext session;

    public AuthorizationService(UserRepository users, JwtProvider jwt, SessionContext session) {
        this.users = users;
        this.jwt = jwt;
        this.session = session;
    }

    /** Authentification (jeton) puis autorisation (rôle relu en base). */
    private User require(Permission permission) {
        JwtValidation token = jwt.validate(session.token());
        if (!token.isValid()) {
            throw new AccessDeniedException("Non authentifié : connectez-vous (jeton absent, expiré ou invalide)");
        }
        User user = users.findByUsername(token.subject())
                .orElseThrow(() -> new AccessDeniedException("Compte inconnu"));
        if (!user.role().has(permission)) {
            throw new AccessDeniedException("Access Denied : " + user.username() + " (" + user.role()
                    + ") n'a pas la permission " + permission);
        }
        return user;
    }

    public User viewProfile() { return require(Permission.VIEW_PROFILE); }

    public List<User> listUsers() {
        require(Permission.LIST_USERS);
        return users.findAll();
    }

    public void toggleRole(String username) {
        User admin = require(Permission.CHANGE_ROLE);
        if (admin.username().equals(username)) {
            throw new SecurityLabException("Un administrateur ne peut pas modifier son propre rôle");
        }
        User target = users.findByUsername(username)
                .orElseThrow(() -> new SecurityLabException("Utilisateur introuvable"));
        users.updateRole(username, target.role() == Role.USER ? Role.ADMIN : Role.USER);
    }
}
