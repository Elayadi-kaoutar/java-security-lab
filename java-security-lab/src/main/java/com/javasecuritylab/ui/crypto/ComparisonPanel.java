package com.javasecuritylab.ui.crypto;

import com.javasecuritylab.ui.component.LabPanel;
import com.javasecuritylab.ui.component.ResultTable;
import java.util.List;

public class ComparisonPanel extends LabPanel {
    public ComparisonPanel() {
        super("Symétrique ou asymétrique ?", "TLS combine les deux : l'asymétrique authentifie, le symétrique protège les données.");
        ResultTable table = add(new ResultTable(6, "Critère", "AES-256", "RSA 2048"));
        table.setRows(List.of(
                new String[]{"Clés", "Une clé secrète partagée", "Paire publique / privée"},
                new String[]{"Vitesse", "Très rapide", "Lent"},
                new String[]{"Taille des données", "Grands volumes", "190 octets avec OAEP"},
                new String[]{"Distribution", "Difficile", "La clé publique est diffusable"},
                new String[]{"Usage", "Fichiers, bases, flux", "Signatures, échange de clés"},
                new String[]{"Sécurité estimée", "256 bits", "Environ 112 bits"}));
    }
}
