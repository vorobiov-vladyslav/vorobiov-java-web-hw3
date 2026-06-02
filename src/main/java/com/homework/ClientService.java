package com.homework;

import com.homework.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClientService {

    private static final int NAME_MIN_LENGTH = 2;
    private static final int NAME_MAX_LENGTH = 1000;

    private final Connection connection;

    public ClientService(Connection connection) {
        this.connection = connection;
    }

    public long create(String name) {
        String validName = validateName(name);
        String sql = "INSERT INTO client (name) VALUES (?)";
        try (PreparedStatement ps =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, validName);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new IllegalStateException("Failed to obtain generated id for client");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create client", e);
        }
    }

    public String getById(long id) {
        validateId(id);
        String sql = "SELECT name FROM client WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
                throw new ClientNotFoundException(id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to read client by id=" + id, e);
        }
    }

    public void setName(long id, String name) {
        validateId(id);
        String validName = validateName(name);
        String sql = "UPDATE client SET name = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, validName);
            ps.setLong(2, id);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new ClientNotFoundException(id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update client id=" + id, e);
        }
    }

    public void deleteById(long id) {
        validateId(id);
        String sql = "DELETE FROM client WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            int deleted = ps.executeUpdate();
            if (deleted == 0) {
                throw new ClientNotFoundException(id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete client id=" + id, e);
        }
    }

    public List<Client> listAll() {
        String sql = "SELECT id, name FROM client ORDER BY id";
        List<Client> clients = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clients.add(new Client(rs.getLong("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to list clients", e);
        }
        return clients;
    }

    private String validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Client name must not be null");
        }
        String trimmed = name.trim();
        if (trimmed.length() < NAME_MIN_LENGTH || trimmed.length() > NAME_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Client name length must be between " + NAME_MIN_LENGTH
                            + " and " + NAME_MAX_LENGTH + " characters");
        }
        return trimmed;
    }

    private void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Client id must be positive, got: " + id);
        }
    }
}
