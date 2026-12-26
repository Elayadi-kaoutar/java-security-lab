package com.javasecuritylab.model;

public record CertificateInfo(String subject, String issuer, String validFrom, String validUntil,
                              String publicKey, String signatureAlgorithm, String fingerprint) { }
