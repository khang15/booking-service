package vn.jitsu.bookingservice.application.port.outbound;

public interface LockRepository {
    boolean acquireLock(String key);
    void releaseLock(String key);
}
