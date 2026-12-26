package com.javasecuritylab.app;

import com.javasecuritylab.controller.auth.*;
import com.javasecuritylab.controller.crypto.*;
import com.javasecuritylab.controller.vulnerability.*;
import com.javasecuritylab.repository.Database;
import com.javasecuritylab.repository.JdbcUserRepository;
import com.javasecuritylab.security.jwt.HmacJwtProvider;
import com.javasecuritylab.security.password.BcryptPasswordHasher;
import com.javasecuritylab.service.auth.*;
import com.javasecuritylab.service.crypto.*;
import com.javasecuritylab.service.oauth.OAuth2SimulationService;
import com.javasecuritylab.service.tls.*;
import com.javasecuritylab.service.vulnerability.*;
import com.javasecuritylab.ui.MainFrame;
import com.javasecuritylab.ui.auth.*;
import com.javasecuritylab.ui.crypto.*;
import com.javasecuritylab.ui.vulnerability.*;
import java.io.IOException;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComponent;

/** Seul endroit où les couches sont assemblées (injection de dépendances manuelle). */
public class ApplicationContext {
    public MainFrame createMainFrame(AppConfig config) throws IOException {
        Files.createDirectories(config.dataDirectory());
        Database database = new Database("jdbc:sqlite:" + config.dataDirectory().resolve("lab.db"));
        database.initialize();

        byte[] jwtSecret = new byte[32];
        new SecureRandom().nextBytes(jwtSecret);
        var users = new JdbcUserRepository(database);
        var jwt = new HmacJwtProvider(jwtSecret, Clock.systemUTC());
        var session = new SessionContext();
        var authentication = new AuthenticationService(users, new BcryptPasswordHasher(12), jwt, session);
        var authorization = new AuthorizationService(users, jwt, session);
        var encryption = new EncryptionService();
        var certificates = new CertificateService(config.dataDirectory().resolve("tls"), config.keystorePassword());
        var tls = new TlsDemoService(certificates, config.keystorePassword());

        var aes = new AesPanel();
        var rsa = new RsaPanel();
        var hashing = new HashingPanel();
        var tlsPanel = new TlsPanel();
        new AesController(aes, encryption);
        new RsaController(rsa, encryption);
        new HashingController(hashing, new HashingService());
        new TlsController(tlsPanel, tls);

        var login = new LoginPanel();
        var access = new AuthorizationPanel();
        var oauth = new OAuthPanel();
        new LoginController(login, authentication);
        new JwtController(login, authentication);
        new AccessController(access, authorization);
        new OAuthController(oauth, new OAuth2SimulationService());

        var sql = new SqlInjectionPanel();
        var xss = new XssPanel();
        var csrf = new CsrfPanel();
        new SqlInjectionController(sql, new SqlInjectionService());
        new XssController(xss, new XssService());
        new CsrfController(csrf, new CsrfService());

        var categories = new LinkedHashMap<String, Map<String, JComponent>>();
        categories.put("Cryptography & TLS", tabs("AES-256", aes, "RSA", rsa,
                "AES / RSA", new ComparisonPanel(), "Hashing", hashing, "SSL / TLS", tlsPanel));
        categories.put("Authentication & Authorization", tabs("Authentification & JWT", login,
                "Autorisation", access, "OAuth2", oauth));
        categories.put("Vulnerability Protection", tabs("SQL Injection", sql, "XSS", xss, "CSRF", csrf,
                "Bonnes pratiques", new BestPracticesPanel()));
        return new MainFrame(categories);
    }

    private static Map<String, JComponent> tabs(Object... pairs) {
        var tabs = new LinkedHashMap<String, JComponent>();
        for (int i = 0; i < pairs.length; i += 2) tabs.put((String) pairs[i], (JComponent) pairs[i + 1]);
        return tabs;
    }
}
