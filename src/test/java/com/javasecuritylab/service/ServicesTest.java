package com.javasecuritylab.service;

import static org.junit.jupiter.api.Assertions.*;

import com.javasecuritylab.model.Role;
import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.repository.Database;
import com.javasecuritylab.repository.JdbcUserRepository;
import com.javasecuritylab.security.jwt.HmacJwtProvider;
import com.javasecuritylab.security.password.BcryptPasswordHasher;
import com.javasecuritylab.service.auth.*;
import com.javasecuritylab.service.oauth.OAuth2SimulationService;
import com.javasecuritylab.service.tls.CertificateService;
import com.javasecuritylab.service.tls.TlsDemoService;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ServicesTest {
    @TempDir Path directory;

    @Test
    void rolesAreEnforced() {
        var database = new Database("jdbc:sqlite:" + directory.resolve("test.db"));
        database.initialize();
        var users = new JdbcUserRepository(database);
        var jwt = new HmacJwtProvider(new byte[32], Clock.systemUTC());
        var session = new SessionContext();
        var authentication = new AuthenticationService(users, new BcryptPasswordHasher(4), jwt, session);
        var authorization = new AuthorizationService(users, jwt, session);

        assertThrows(AccessDeniedException.class, authorization::viewProfile);
        assertEquals(Role.ADMIN, authentication.register("chef", "motdepasse1".toCharArray()));
        assertEquals(Role.USER, authentication.register("alice", "motdepasse2".toCharArray()));
        assertThrows(SecurityLabException.class, () -> authentication.login("alice", "faux".toCharArray()));

        authentication.login("alice", "motdepasse2".toCharArray());
        assertEquals("alice", authorization.viewProfile().username());
        assertThrows(AccessDeniedException.class, authorization::listUsers);

        authentication.login("chef", "motdepasse1".toCharArray());
        assertEquals(2, authorization.listUsers().size());
        assertThrows(SecurityLabException.class, () -> authorization.toggleRole("chef"));
    }

    @Test
    void tlsTrustedAndUntrusted() {
        char[] password = "test-only-password".toCharArray();
        var certificates = new CertificateService(directory.resolve("tls"), password);
        var tls = new TlsDemoService(certificates, password);
        tls.generateCertificates();

        var accepted = tls.connect(true);
        assertTrue(accepted.success(), accepted.message());
        assertTrue(accepted.certificate().subject().contains("CN=localhost"));
        var refused = tls.connect(false);
        assertFalse(refused.success());
        assertNotNull(refused.certificate());
    }

    @Test
    void oauthPkceBlocksStolenCode() {
        var oauth = new OAuth2SimulationService();
        assertTrue(oauth.run(true, false).getLast().message().startsWith("Profil"));
        assertTrue(oauth.run(true, true).getLast().message().startsWith("invalid_grant"));
    }
}
