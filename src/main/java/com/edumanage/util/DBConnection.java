package com.edumanage.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized HikariCP database connection manager for MySQL 8.
 */
public final class DBConnection {
    private static volatile HikariDataSource dataSource;

    private DBConnection() {
    }

    private static HikariDataSource getDataSource() {
        if (dataSource == null) {
            synchronized (DBConnection.class) {
                if (dataSource == null) {
                    dataSource = initDataSource();
                }
            }
        }
        return dataSource;
    }

    private static HikariDataSource initDataSource() {
        String url = ConfigLoader.get(
                "db.url",
                "EDUMANAGE_DB_URL",
                "jdbc:mysql://localhost:3306/edumanage_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
        );
        String username = ConfigLoader.get("db.username", "EDUMANAGE_DB_USER", "root");
        String password = ConfigLoader.get("db.password", "EDUMANAGE_DB_PASSWORD", "");

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(ConfigLoader.getInt("db.pool.maxSize", 10));
        config.setMinimumIdle(ConfigLoader.getInt("db.pool.minIdle", 2));
        config.setConnectionTimeout(10_000);
        config.setIdleTimeout(300_000);
        config.setMaxLifetime(1_200_000);
        config.setPoolName("EduManagePool");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        return new HikariDataSource(config);
    }

    /**
     * Acquires a pooled JDBC connection to {@code edumanage_db}.
     */
    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    /**
     * Verifies live database connectivity by running a lightweight probe query.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) == 1;
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Returns live database connectivity, server metadata, and HikariCP pool metrics.
     */
    public static Map<String, Object> getHealthSnapshot() {
        Map<String, Object> info = new LinkedHashMap<>();
        long startNs = System.nanoTime();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1");
             ResultSet rs = ps.executeQuery()) {
            boolean ok = rs.next() && rs.getInt(1) == 1;
            long latencyMs = Math.max(1L, (System.nanoTime() - startNs) / 1_000_000L);
            DatabaseMetaData meta = conn.getMetaData();
            info.put("databaseConnected", ok);
            info.put("latencyMs", latencyMs);
            info.put("databaseProduct", meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
        } catch (Exception ex) {
            info.put("databaseConnected", false);
            info.put("error", ex.getMessage());
        }

        HikariDataSource ds = dataSource;
        if (ds != null && ds.getHikariPoolMXBean() != null) {
            HikariPoolMXBean pool = ds.getHikariPoolMXBean();
            info.put("poolName", ds.getPoolName());
            info.put("activeConnections", pool.getActiveConnections());
            info.put("idleConnections", pool.getIdleConnections());
            info.put("totalConnections", pool.getTotalConnections());
            info.put("maxPoolSize", ds.getMaximumPoolSize());
        }
        info.put("javaVersion", System.getProperty("java.version"));
        return info;
    }

    /**
     * Closes the connection pool cleanly on application shutdown.
     */
    public static void shutdown() {
        HikariDataSource ds = dataSource;
        if (ds != null && !ds.isClosed()) {
            ds.close();
            dataSource = null;
        }
    }
}
