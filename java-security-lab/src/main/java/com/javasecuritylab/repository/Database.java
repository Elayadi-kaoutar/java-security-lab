package com.javasecuritylab.repository;

import com.javasecuritylab.model.SecurityLabException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Ouvre les connexions JDBC et crée le schéma. */
public class Database {
    private final String url;

    public Database(String url) { this.url = url; }

    public Connection open() throws SQLException { return DriverManager.getConnection(url); }

    public void initialize() {
        try (Connection c = open(); Statement s = c.createStatement()) {
            s.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL,
                        role TEXT NOT NULL CHECK (role IN ('ADMIN','USER')))""");
        } catch (SQLException e) {
            throw new SecurityLabException("Initialisation de la base impossible", e);
        }
    }
}
