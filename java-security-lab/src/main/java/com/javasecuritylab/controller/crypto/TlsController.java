package com.javasecuritylab.controller.crypto;

import com.javasecuritylab.controller.BackgroundTask;
import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.model.TlsResult;
import com.javasecuritylab.service.tls.TlsDemoService;

public class TlsController {
    public interface View extends StatusView {
        void showResult(TlsResult result);
        void onGenerate(Runnable action);
        void onTrusted(Runnable action);
        void onUntrusted(Runnable action);
    }

    private final View view;
    private final TlsDemoService service;

    public TlsController(View view, TlsDemoService service) {
        this.view = view;
        this.service = service;
        view.onGenerate(() -> BackgroundTask.run(view, () -> {
            service.generateCertificates();
            return true;
        }, done -> view.showStatus(true, "Keystore et truststores générés avec keytool")));
        view.onTrusted(() -> connect(true));
        view.onUntrusted(() -> connect(false));
    }

    private void connect(boolean trusted) {
        BackgroundTask.run(view, () -> service.connect(trusted), result -> {
            view.showResult(result);
            view.showStatus(result.success(), result.message());
        });
    }
}
