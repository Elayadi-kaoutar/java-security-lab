package com.javasecuritylab.ui.crypto;

import com.javasecuritylab.controller.crypto.TlsController;
import com.javasecuritylab.model.CertificateInfo;
import com.javasecuritylab.model.TlsResult;
import com.javasecuritylab.ui.component.LabPanel;
import com.javasecuritylab.ui.component.ResultTable;
import com.javasecuritylab.ui.component.StyledButton;
import com.javasecuritylab.ui.theme.DarkTheme;
import java.util.ArrayList;
import java.util.List;

public class TlsPanel extends LabPanel implements TlsController.View {
    private final StyledButton generate = new StyledButton("1. Générer les certificats", DarkTheme.PURPLE);
    private final StyledButton trusted = new StyledButton("2. Certificat approuvé", DarkTheme.GREEN);
    private final StyledButton untrusted = new StyledButton("3. Certificat non approuvé", DarkTheme.RED);
    private final ResultTable steps = new ResultTable(9, "Étape", "Source", "Détail");
    private final ResultTable certificate = new ResultTable(7, "Champ", "Valeur");

    public TlsPanel() {
        super("SSL/TLS avec JSSE", "Serveur SSLServerSocket et client SSLSocket en TLS 1.3 sur localhost. "
                + "« Observé » : constaté par le programme. « Théorie » : JSSE n'expose pas chaque message.");
        buttons(generate, trusted, untrusted);
        add(steps);
        add(certificate);
    }

    @Override
    public void showResult(TlsResult result) {
        steps.setRows(result.steps().stream()
                .map(s -> new String[]{s.name(), s.observed() ? "Observé" : "Théorie", s.detail()}).toList());
        List<String[]> rows = new ArrayList<>();
        CertificateInfo c = result.certificate();
        if (c != null) {
            rows.add(new String[]{"Subject", c.subject()});
            rows.add(new String[]{"Issuer", c.issuer()});
            rows.add(new String[]{"Valide du", c.validFrom()});
            rows.add(new String[]{"Valide jusqu'au", c.validUntil()});
            rows.add(new String[]{"Public Key", c.publicKey()});
            rows.add(new String[]{"Signature Algorithm", c.signatureAlgorithm()});
            rows.add(new String[]{"Empreinte SHA-256", c.fingerprint()});
        }
        certificate.setRows(rows);
    }

    @Override public void onGenerate(Runnable a) { generate.on(a); }
    @Override public void onTrusted(Runnable a) { trusted.on(a); }
    @Override public void onUntrusted(Runnable a) { untrusted.on(a); }
}
