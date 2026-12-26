package com.javasecuritylab.security.tls;

import java.net.Socket;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.function.Consumer;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.X509ExtendedTrustManager;

/** Observe le certificat présenté puis délègue TOUTE la validation au TrustManager du JDK. */
public class ObservingTrustManager extends X509ExtendedTrustManager {
    private final X509ExtendedTrustManager delegate;
    private final Consumer<X509Certificate> observer;

    public ObservingTrustManager(X509ExtendedTrustManager delegate, Consumer<X509Certificate> observer) {
        this.delegate = delegate;
        this.observer = observer;
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String type, Socket socket) throws CertificateException {
        observer.accept(chain[0]);
        delegate.checkServerTrusted(chain, type, socket);
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String type, SSLEngine engine) throws CertificateException {
        observer.accept(chain[0]);
        delegate.checkServerTrusted(chain, type, engine);
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String type) throws CertificateException {
        observer.accept(chain[0]);
        delegate.checkServerTrusted(chain, type);
    }

    @Override
    public void checkClientTrusted(X509Certificate[] c, String t, Socket s) throws CertificateException {
        delegate.checkClientTrusted(c, t, s);
    }

    @Override
    public void checkClientTrusted(X509Certificate[] c, String t, SSLEngine e) throws CertificateException {
        delegate.checkClientTrusted(c, t, e);
    }

    @Override
    public void checkClientTrusted(X509Certificate[] c, String t) throws CertificateException {
        delegate.checkClientTrusted(c, t);
    }

    @Override
    public X509Certificate[] getAcceptedIssuers() { return delegate.getAcceptedIssuers(); }
}
