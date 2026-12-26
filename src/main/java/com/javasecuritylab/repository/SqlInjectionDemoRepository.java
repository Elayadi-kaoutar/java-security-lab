package com.javasecuritylab.repository;

import com.javasecuritylab.model.LoginAttempt;
import com.javasecuritylab.model.SecurityLabException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * BASE FICTIVE EN MÉMOIRE, isolée de la base des utilisateurs.
 * loginVulnerable est volontairement dangereuse : ne jamais la réutiliser.
 */
public class SqlInjectionDemoRepository implements AutoCloseable {
    private final Connection connection;

    public SqlInjectionDemoRepository(Map<String, String> passwordHashByUser) {
        try {
            connection = new Database("jdbc:sqlite::memory:").open();
            try (Statement s = connection.createStatement()) {
                s.execute("CREATE TABLE demo_accounts(username TEXT, password_hash TEXT)");
            }
            try (PreparedStatement insert = connection.prepareStatement("INSERT INTO demo_accounts VALUES (?, ?)")) {
                for (var account : passwordHashByUser.entrySet()) {
                    insert.setString(1, account.getKey());
                    insert.setString(2, account.getValue());
                    insert.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new SecurityLabException("Base de démonstration indisponible", e);
        }
    }

    /** VULNÉRABLE : la saisie est concaténée dans la requête (Statement). */
    public synchronized LoginAttempt loginVulnerable(String username, String passwordHash) {
        String sql = "SELECT username FROM demo_accounts WHERE username = '" + username
                + "' AND password_hash = '" + passwordHash + "'";
        try (Statement s = connection.createStatement(); ResultSet r = s.executeQuery(sql)) {
            return attempt(sql, r);
        } catch (SQLException e) {
            return new LoginAttempt(false, sql + "   -> erreur de syntaxe SQL", List.of());
        }
    }

    /** SÉCURISÉE : la saisie reste une donnée (PreparedStatement). */
    public synchronized LoginAttempt loginSecure(String username, String passwordHash) {
        String sql = "SELECT username FROM demo_accounts WHERE username = ? AND password_hash = ?";
        try (PreparedStatement s = connection.prepareStatement(sql)) {
            s.setString(1, username);
            s.setString(2, passwordHash);
            try (ResultSet r = s.executeQuery()) {
                return attempt(sql, r);
            }
        } catch (SQLException e) {
            throw new SecurityLabException("Requête impossible", e);
        }
    }

    private LoginAttempt attempt(String sql, ResultSet r) throws SQLException {
        List<String> accounts = new ArrayList<>();
        while (r.next()) accounts.add(r.getString(1));
        return new LoginAttempt(!accounts.isEmpty(), sql, accounts);
    }

    @Override
    public void close() throws SQLException { connection.close(); }
}
