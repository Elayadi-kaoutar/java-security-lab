package com.javasecuritylab.security.tls;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;

/** Serveur TLS local (boucle locale uniquement) qui traite une seule connexion. */
public class TlsServer implements AutoCloseable {
    private final SSLServerSocket serverSocket;

    public TlsServer(SSLContext context) throws IOException {
        serverSocket = (SSLServerSocket) context.getServerSocketFactory()
                .createServerSocket(0, 1, InetAddress.getLoopbackAddress());
        serverSocket.setEnabledProtocols(new String[]{"TLSv1.3"});
        serverSocket.setSoTimeout(5000);
        Thread thread = new Thread(this::serveOnce, "tls-server");
        thread.setDaemon(true);
        thread.start();
    }

    public int port() { return serverSocket.getLocalPort(); }

    private void serveOnce() {
        try (SSLSocket socket = (SSLSocket) serverSocket.accept()) {
            socket.setSoTimeout(5000);
            var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            var out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            out.println("Serveur TLS : message reçu « " + in.readLine() + " »");
        } catch (IOException e) {
            // Attendu lorsque le client refuse le certificat : le client affiche l'erreur.
        }
    }

    @Override
    public void close() throws IOException { serverSocket.close(); }
}
