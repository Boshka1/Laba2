package repositories;

import db.DatabaseConnection;
import models.Client;
import models.ClientShort;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ClientRepDB {
    private final DatabaseConnection db;

    public ClientRepDB() {
        this(DatabaseConnection.getInstance());
    }

    public ClientRepDB(DatabaseConnection db) {
        if (db == null) {
            throw new IllegalArgumentException("Подключение к БД не может быть null");
        }
        this.db = db;
    }

    public DatabaseConnection getDb() {
        return db;
    }

    public Client getById(int id) {
        String sql = "SELECT id, name, activity_type, address, phone, inn, email FROM clients WHERE id = ?";
        return db.queryOne(sql, ClientRepDB::mapRowToClient, id);
    }

    public List<ClientShort> getKNShortList(int k, int n) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException("Параметры k и n должны быть >= 1");
        }
        int offset = (k - 1) * n;
        String sql = "SELECT id, name, activity_type, phone FROM clients ORDER BY id ASC LIMIT ? OFFSET ?";
        return db.queryList(sql, ClientRepDB::mapRowToClientShort, n, offset);
    }

    public Client add(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Объект Client не может быть null");
        }
        String sql = "INSERT INTO clients (name, activity_type, address, phone, inn, email) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        int generatedId = db.executeInsertReturningId(
                sql,
                client.getName(),
                client.getActivityType(),
                client.getAddress(),
                client.getPhone(),
                client.getInn(),
                client.getEmail()
        );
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

    public Client replaceById(int id, Client updatedData) {
        if (updatedData == null) {
            throw new IllegalArgumentException("Объект Client не может быть null");
        }
        String sql = "UPDATE clients SET name = ?, activity_type = ?, address = ?, phone = ?, inn = ?, email = ? "
                + "WHERE id = ?";
        int affected = db.executeUpdate(
                sql,
                updatedData.getName(),
                updatedData.getActivityType(),
                updatedData.getAddress(),
                updatedData.getPhone(),
                updatedData.getInn(),
                updatedData.getEmail(),
                id
        );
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
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        return db.executeUpdate(sql, id) > 0;
    }

    public int getCount() {
        String sql = "SELECT COUNT(*) FROM clients";
        Integer count = db.queryOne(sql, rs -> rs.getInt(1));
        return count != null ? count : 0;
    }

    public static Client mapRowToClient(ResultSet rs) throws SQLException {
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

    public static ClientShort mapRowToClientShort(ResultSet rs) throws SQLException {
        return new ClientShort(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("activity_type"),
                rs.getString("phone")
        );
    }
}
