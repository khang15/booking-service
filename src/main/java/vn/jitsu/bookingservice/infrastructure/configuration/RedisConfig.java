package vn.jitsu.bookingservice.infrastructure.configuration;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class RedisConfig {
    private RedisConfig() {}

    public static JedisPool create() {
        String host = System.getenv().getOrDefault("REDIS_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("REDIS_PORT", "6379"));
        int database = Integer.parseInt(System.getenv().getOrDefault("REDIS_DATABASE", "0"));

        return createPool(host, port, null, database, 100000);
    }

    public static JedisPool createPool(
            String host,
            int port,
            String password, // có thể null/empty
            int database,
            int timeoutMs
    ) {
        JedisPoolConfig cfg = new JedisPoolConfig();
        cfg.setMaxTotal(16);
        cfg.setMaxIdle(8);
        cfg.setMinIdle(0);
        cfg.setTestOnBorrow(true);
        cfg.setTestWhileIdle(true);

        if (password == null || password.isBlank()) {
            return new JedisPool(cfg, host, port, timeoutMs, null, database);
        } else {
            return new JedisPool(cfg, host, port, timeoutMs, password, database);
        }
    }
}
