package vn.jitsu.bookingservice.infrastructure.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.util.Properties;

public final class DatasourceFactory {
    private void DataSourceFactory() {}

    public static DataSource create() {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("DB_PORT", "3306"));
        String db   = System.getenv().getOrDefault("DB_NAME", "booking_service");
        String user = System.getenv().getOrDefault("DB_USER", "demo_user");
        String pass = System.getenv().getOrDefault("DB_PASS", "demo_pass");

        return createMySqlDataSource(host, port, db, user, pass);
    }

    public static DataSource createMySqlDataSource(
            String host, int port, String database,
            String user, String pass
    ) {
        String jdbcUrl = String.format(
                "jdbc:mysql://%s:%d/%s" +
                        "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                host, port, database
        );

        Properties p = new Properties();
        p.setProperty("jdbcUrl", jdbcUrl);
        p.setProperty("username", user);
        p.setProperty("password", pass);

        // Pool config cơ bản
        p.setProperty("maximumPoolSize", "10");
        p.setProperty("minimumIdle", "2");
        p.setProperty("connectionTimeout", "10000");
        p.setProperty("idleTimeout", "600000");
        p.setProperty("maxLifetime", "1800000");


        p.setProperty("keepaliveTime", "300000");    // 5m
        p.setProperty("validationTimeout", "5000");  // 5s

        p.setProperty("autoCommit", "false");


        HikariConfig config = new HikariConfig(p);
        return new HikariDataSource(config);
    }
}
