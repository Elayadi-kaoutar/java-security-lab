package com.javasecuritylab.controller;

import com.javasecuritylab.model.SecurityLabException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingWorker;

/** Exécute un traitement hors de l'EDT et gère les erreurs sans exposer de détails internes. */
public final class BackgroundTask {
    private static final Logger LOG = Logger.getLogger(BackgroundTask.class.getName());

    private BackgroundTask() { }

    public static <T> void run(StatusView view, Callable<T> work, Consumer<T> onSuccess) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception { return work.call(); }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    if (e.getCause() instanceof SecurityLabException known) {
                        view.showStatus(false, known.getMessage());
                    } else {
                        LOG.log(Level.SEVERE, "Erreur inattendue", e.getCause());
                        view.showStatus(false, "Erreur interne. Consultez le journal.");
                    }
                }
            }
        }.execute();
    }
}
