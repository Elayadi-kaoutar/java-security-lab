package com.javasecuritylab.controller.crypto;

import com.javasecuritylab.controller.BackgroundTask;
import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.service.crypto.EncryptionService;

public class AesController {
    public interface View extends StatusView {
        String plainText();
        String cipherText();
        void showKey(String key);
        void showCipherText(String text);
        void showPlainText(String text);
        void onGenerate(Runnable action);
        void onEncrypt(Runnable action);
        void onDecrypt(Runnable action);
    }

    public AesController(View view, EncryptionService service) {
        view.onGenerate(() -> BackgroundTask.run(view, service::generateAesKey, key -> {
            view.showKey(key);
            view.showStatus(true, "Clé AES-256 générée");
        }));
        view.onEncrypt(() -> {
            String text = view.plainText();
            BackgroundTask.run(view, () -> service.encryptAes(text), result -> {
                view.showCipherText(result);
                view.showStatus(true, "Texte chiffré (AES-GCM)");
            });
        });
        view.onDecrypt(() -> {
            String text = view.cipherText();
            BackgroundTask.run(view, () -> service.decryptAes(text), result -> {
                view.showPlainText(result);
                view.showStatus(true, "Texte déchiffré et intégrité vérifiée");
            });
        });
    }
}
