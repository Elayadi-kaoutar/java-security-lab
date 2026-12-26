package com.javasecuritylab.model;

import java.util.List;

public record TlsResult(boolean success, String message, List<HandshakeStep> steps,
                        CertificateInfo certificate) { }
