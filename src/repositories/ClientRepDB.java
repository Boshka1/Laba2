package repositories;

import models.Client;
import models.ClientShort;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientRepDB {
    private final String url;
    private final String user;
    private final String password;

    public ClientRepDB(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public Client getById(int id) {
        String sql = "SELECT id, name, activity_type, address, phone, inn, email FROM clients WHERE id = ?";
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToClient(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения клиента по ID из БД", e);
        }
    }

    public List<ClientShort> getKNShortList(int k, int n) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException("Параметры k и n должны быть >= 1");
        }
        int offset = (k - 1) * n;
        String sql = "SELECT id, name, activity_type, phone FROM clients ORDER BY id ASC LIMIT ? OFFSET ?";
        List<ClientShort> result = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, n);
            stmt.setInt(2, offset);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRowToClientShort(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения списка ClientShort из БД", e);
        }
    }

    public Client add(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Объект Client не может быть null");
        }
        String sql = "INSERT INTO clients (name, activity_type, address, phone, inn, email) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, client.getName());
            stmt.setString(2, client.getActivityType());
            stmt.setString(3, client.getAddress());
            stmt.setString(4, client.getPhone());
            stmt.setString(5, client.getInn());
            stmt.setString(6, client.getEmail());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    return new Client(
                            generatedId,
                            client.getName(),
                            client.getActivityType(),
                            client.getAddress(),
                            client.getPhone(),
                            client.getInn(),
                            client.getEmail()
                    );
                }
                throw new RuntimeException("БД не вернула сгенерированный ID");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления клиента в БД: " + e.getMessage(), e);
        }
    }

    public Client replaceById(int id, Client updatedData) {
        if (updatedData == null) {
            throw new IllegalArgumentException("Объект Client не может быть null");
        }
        String sql = "UPDATE clients SET name = ?, activity_type = ?, address = ?, phone = ?, inn = ?, email = ? "
                + "WHERE id = ?";
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, updatedData.getName());
            stmt.setString(2, updatedData.getActivityType());
            stmt.setString(3, updatedData.getAddress());
            stmt.setString(4, updatedData.getPhone());
            stmt.setString(5, updatedData.getInn());
            stmt.setString(6, updatedData.getEmail());
            stmt.setInt(7, id);
            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new IllegalArgumentException("Клиент с ID " + id + " не найден в БД");
            }
            return new Client(
                    id,
                    updatedData.getName(),
                    updatedData.getActivityType(),
                    updatedData.getAddress(),
                    updatedData.getPhone(),
                    updatedData.getInn(),
                    updatedData.getEmail()
            );
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления клиента в БД: " + e.getMessage(), e);
        }
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления клиента из БД", e);
        }
    }

    public int getCount() {
        String sql = "SELECT COUNT(*) FROM clients";
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка подсчёта клиентов в БД", e);
        }
    }

    private static Client mapRowToClient(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("activity_type"),
                rs.getString("address"),
                rs.getString("phone"),
                rs.getString("inn"),
                rs.getString("email")
        );
    }

    private static ClientShort mapRowToClientShort(ResultSet rs) throws SQLException {
        return new ClientShort(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("activity_type"),
                rs.getString("phone")
        );
    }
}
