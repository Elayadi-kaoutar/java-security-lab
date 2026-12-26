package com.javasecuritylab.service.tls;

import com.javasecuritylab.model.CertificateInfo;
import com.javasecuritylab.model.HandshakeStep;
import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.model.TlsResult;
import com.javasecuritylab.security.tls.SslContextFactory;
import com.javasecuritylab.security.tls.TlsClient;
import com.javasecuritylab.security.tls.TlsServer;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.net.ssl.SSLException;

/** Lance un vrai serveur TLS local puis s'y connecte. */
public class TlsDemoService {
    private final CertificateService certificates;
    private final char[] password;
    private final SslContextFactory contexts = new SslContextFactory();

    public  TlsDemoService(CertificateService certificates, char[] password) {
        this.certificates = certificates;
        this.password = password.clone();
    }

    public synchronized  void   generateCertificates() { certificates.generate(); }

    public  synchronized TlsResult connect(boolean trusted) {
        if (!certificates.isReady()) throw new SecurityLabException("Générez d'abord les certificats");
        List<HandshakeStep> steps = new ArrayList<>();
        AtomicReference<X509Certificate> seen = new AtomicReference<>();
        try {
            var serverContext = contexts.server(certificates.keyStore(), password);
            var clientContext = contexts.client(
                    trusted ? certificates.trustStore() : certificates.untrustedTrustStore(), password, seen::set);
            try (TlsServer server = new TlsServer(serverContext)) {
                steps.add(new HandshakeStep("Serveur démarré", "SSLServerSocket sur le port " + server.port(), true));
                steps.add(new HandshakeStep("ClientHello", "Versions, suites et part de clé du client", false));
                steps.add(new HandshakeStep("ServerHello", "Choix de la suite et part de clé du serveur", false));
                steps.add(new HandshakeStep("Certificate + CertificateVerify",
                        "Le serveur prouve qu'il détient la clé privée", false));
                var exchange = new TlsClient().send(clientContext, server.port(), "Bonjour");
                steps.add(new HandshakeStep("Certificat vérifié", "Accepté par le truststore, nom d'hôte valide", true));
                steps.add(new HandshakeStep("Finished", "Handshake terminé, clés de session établies", true));
                steps.add(new HandshakeStep("Paramètres négociés",
                        exchange.protocol() + " / " + exchange.cipherSuite(), true));
                steps.add(new HandshakeStep("Données chiffrées", exchange.reply(), true));
                return new TlsResult(true, "Connexion TLS établie", steps, info(seen));
            }
        } catch (SSLException e) {
            steps.add(new HandshakeStep("Échec du handshake", e.getMessage(), true));
            return new TlsResult(false, "Connexion refusée : " + e.getMessage(), steps, info(seen));
        } catch (IOException | GeneralSecurityException e) {
            throw new SecurityLabException("Démonstration TLS impossible (mot de passe du keystore ? "
                    + "régénérez les certificats)", e);
        }
    }

    private CertificateInfo info(AtomicReference<X509Certificate> seen) {
        return seen.get() == null ? null : certificates.describe(seen.get());
    }
}
