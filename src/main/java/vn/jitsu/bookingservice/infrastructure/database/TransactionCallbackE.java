package vn.jitsu.bookingservice.infrastructure.database;

@FunctionalInterface
public interface TransactionCallbackE<T, E extends Exception> {
    T doInTransaction() throws E;
}
