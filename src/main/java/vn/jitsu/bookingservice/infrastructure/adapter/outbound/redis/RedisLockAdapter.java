package vn.jitsu.bookingservice.infrastructure.adapter.outbound.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.params.SetParams;
import vn.jitsu.bookingservice.application.port.outbound.LockRepository;

public class RedisLockAdapter implements LockRepository {

    private static final String DEFAULT_NS = "lock:";

    private final JedisPool pool;
    private final long ttlMillis;
    private final String namespace;


    public RedisLockAdapter(JedisPool pool) {
        this.pool = pool;
        this.ttlMillis = 10_000;
        this.namespace = DEFAULT_NS;
    }

    @Override
    public boolean acquireLock(String key) {
        String redisKey = k(key);

        try (Jedis jedis = pool.getResource()) {
            SetParams params = SetParams.setParams().nx().px(ttlMillis);
            String ok = jedis.set(redisKey, "1", params);
            return "OK".equals(ok);
        }
    }

    @Override
    public void releaseLock(String key) {
        try (Jedis jedis = pool.getResource()) {
            jedis.del(k(key));
        }
    }

    private String k(String key) {
        return namespace + key;
    }
}
