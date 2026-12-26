package com.javasecuritylab.repository;

import com.javasecuritylab.model.Role;
import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Toutes les requêtes sont paramétrées. */
public class JdbcUserRepository implements UserRepository {
    private static final String SELECT = "SELECT id, username, password_hash, role FROM users";
    private final Database database;

    public JdbcUserRepository(Database database) { this.database = database; }

    @Override
    public Optional<User> findByUsername(String username) {
        return query(SELECT + " WHERE username = ?", username).stream().findFirst();
    }

    @Override
    public List<User> findAll() { return query(SELECT + " ORDER BY id"); }

    @Override
    public void save(String username, String passwordHash, Role role) {
        update("INSERT INTO users(username, password_hash, role) VALUES (?, ?, ?)",
                username, passwordHash, role.name());
    }

    @Override
    public void updateRole(String username, Role role) {
        update("UPDATE users SET role = ? WHERE username = ?", role.name(), username);
    }

    private List<User> query(String sql, String... parameters) {
        try (Connection c = database.open(); PreparedStatement s = prepare(c, sql, parameters);
             ResultSet r = s.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (r.next()) {
                users.add(new User(r.getLong(1), r.getString(2), r.getString(3), Role.valueOf(r.getString(4))));
            }
            return users;
        } catch (SQLException e) {
            throw new SecurityLabException("Lecture de la base impossible", e);
        }
    }

    private void update(String sql, String... parameters) {
        try (Connection c = database.open(); PreparedStatement s = prepare(c, sql, parameters)) {
            s.executeUpdate();
        } catch (SQLException e) {
            throw new SecurityLabException("Écriture dans la base impossible", e);
        }
    }

    private PreparedStatement prepare(Connection c, String sql, String... parameters) throws SQLException {
        PreparedStatement statement = c.prepareStatement(sql);
        for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
        return statement;
    }
}
