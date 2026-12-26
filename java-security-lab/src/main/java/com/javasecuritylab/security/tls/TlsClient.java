package com.javasecuritylab.security.tls;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;

public class TlsClient {
    public record Exchange(String protocol, String cipherSuite, String reply) { }

    public Exchange send(SSLContext context, int port, String message) throws IOException {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (var plain = new java.net.Socket(loopback, port);
             SSLSocket socket = (SSLSocket) context.getSocketFactory()
                     .createSocket(plain, "localhost", port, true)) {
            socket.setSoTimeout(5000);
            SSLParameters parameters = socket.getSSLParameters();
            parameters.setEndpointIdentificationAlgorithm("HTTPS"); // vérifie le nom d'hôte
            socket.setSSLParameters(parameters);
            socket.startHandshake();
            SSLSession session = socket.getSession();
            var out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out.println(message);
            return new Exchange(session.getProtocol(), session.getCipherSuite(), in.readLine());
        }
    }
}
