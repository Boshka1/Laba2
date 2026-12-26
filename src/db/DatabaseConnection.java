package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class DatabaseConnection {
    private static volatile DatabaseConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DatabaseConnection(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static DatabaseConnection getInstance(String url, String user, String password) {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection(url, user, password);
                }
            }
        }
        return instance;
    }

    public static DatabaseConnection getInstance() {
        String defaultUrl = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/notary_db");
        String defaultUser = System.getenv().getOrDefault("DB_USER", System.getProperty("user.name"));
        String defaultPassword = System.getenv().getOrDefault("DB_PASSWORD", "");
        return getInstance(defaultUrl, defaultUser, defaultPassword);
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }

    public <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params) {
        List<T> results = new ArrayList<>();
        try (PreparedStatement stmt = prepare(sql, params);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(mapper.map(rs));
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка выполнения SELECT-запроса: " + e.getMessage(), e);
        }
    }

    public <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        try (PreparedStatement stmt = prepare(sql, params);
                ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return mapper.map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка выполнения SELECT-запроса: " + e.getMessage(), e);
        }
    }

    public int executeUpdate(String sql, Object... params) {
        try (PreparedStatement stmt = prepare(sql, params)) {
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка выполнения UPDATE/DELETE-запроса: " + e.getMessage(), e);
        }
    }

    public int executeInsertReturningId(String sql, Object... params) {
        try (PreparedStatement stmt = prepare(sql, params);
                ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new RuntimeException("БД не вернула сгенерированный ID");
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка выполнения INSERT-запроса: " + e.getMessage(), e);
        }
    }

    public synchronized void close() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка закрытия соединения с БД", e);
            }
        }
    }

    private PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        return stmt;
    }
}
