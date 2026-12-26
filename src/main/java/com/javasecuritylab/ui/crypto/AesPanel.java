package com.javasecuritylab.ui.crypto;

import com.javasecuritylab.controller.crypto.AesController;
import com.javasecuritylab.ui.component.LabPanel;
import com.javasecuritylab.ui.component.StyledButton;
import com.javasecuritylab.ui.theme.DarkTheme;
import javax.swing.JTextArea;

public class AesPanel extends LabPanel implements AesController.View {
    private final StyledButton generate = new StyledButton("Générer une clé", DarkTheme.PURPLE);
    private final StyledButton encrypt = new StyledButton("Chiffrer", DarkTheme.GREEN);
    private final StyledButton decrypt = new StyledButton("Déchiffrer", DarkTheme.PURPLE);
    private final JTextArea key, plain, cipher, decrypted;

    public AesPanel() {
        super("AES-256 (symétrique)", "Une même clé secrète chiffre et déchiffre. Mode GCM : confidentialité et intégrité.");
        buttons(generate, encrypt, decrypt);
        key = area("Clé (Base64, affichée pour la démonstration)", 1, false);
        plain = area("Texte clair", 3, true);
        cipher = area("Texte chiffré (modifiez un caractère pour voir le rejet)", 3, true);
        decrypted = area("Texte déchiffré", 3, false);
    }

    @Override public String plainText() { return plain.getText(); }
    @Override public String cipherText() { return cipher.getText(); }
    @Override public void showKey(String value) { key.setText(value); }
    @Override public void showCipherText(String text) { cipher.setText(text); decrypted.setText(""); }
    @Override public void showPlainText(String text) { decrypted.setText(text); }
    @Override public void onGenerate(Runnable a) { generate.on(a); }
    @Override public void onEncrypt(Runnable a) { encrypt.on(a); }
    @Override public void onDecrypt(Runnable a) { decrypt.on(a); }
}
