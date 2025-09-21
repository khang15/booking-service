package vn.jitsu.bookingservice.infrastructure.database;

@FunctionalInterface
public interface TransactionCallback<T> {
    T doInTransaction() throws Exception;
}
