package com.javasecuritylab.ui.crypto;

import com.javasecuritylab.controller.crypto.HashingController;
import com.javasecuritylab.ui.component.LabPanel;
import com.javasecuritylab.ui.component.StyledButton;
import com.javasecuritylab.ui.theme.DarkTheme;
import javax.swing.JTextArea;

public class HashingPanel extends LabPanel implements HashingController.View {
    private final StyledButton hash = new StyledButton("Calculer SHA-256", DarkTheme.GREEN);
    private final StyledButton compare = new StyledButton("Comparer", DarkTheme.PURPLE);
    private final StyledButton avalanche = new StyledButton("Modifier un caractère", DarkTheme.PURPLE);
    private final JTextArea first, second, report;

    public HashingPanel() {
        super("Hashing SHA-256", "Un hachage est à sens unique, sans clé : on ne peut pas le « déchiffrer ». "
                + "Le chiffrement est réversible avec la bonne clé. Pour les mots de passe, on utilise BCrypt, pas SHA-256.");
        first = area("Texte 1", 3, true);
        second = area("Texte 2 (pour la comparaison)", 3, true);
        buttons(hash, compare, avalanche);
        report = area("Résultat", 5, false);
    }

    @Override public String firstText() { return first.getText(); }
    @Override public String secondText() { return second.getText(); }
    @Override public void showReport(String text) { report.setText(text); }
    @Override public void onHash(Runnable a) { hash.on(a); }
    @Override public void onCompare(Runnable a) { compare.on(a); }
    @Override public void onAvalanche(Runnable a) { avalanche.on(a); }
}
