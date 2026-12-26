package com.javasecuritylab.repository;

import static org.junit.jupiter.api.Assertions.*;

import com.javasecuritylab.service.vulnerability.SqlInjectionService;
import org.junit.jupiter.api.Test;

class SqlInjectionTest {
    private final SqlInjectionService service = new SqlInjectionService();

    @Test
    void statementCanBeBypassed() {
        assertTrue(service.attemptVulnerable("admin' --", "faux").success());
        assertEquals(2, service.attemptVulnerable("' OR 1=1 --", "faux").matchedAccounts().size());
    }

    @Test
    void preparedStatementResists() {
        assertFalse(service.attemptSecure("admin' --", "faux").success());
        assertFalse(service.attemptSecure("' OR 1=1 --", "faux").success());
        assertTrue(service.attemptSecure("alice", "demo-alice").success());
    }
}
