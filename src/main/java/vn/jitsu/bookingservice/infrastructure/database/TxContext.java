package vn.jitsu.bookingservice.infrastructure.database;

import java.sql.Connection;

public class TxContext {
    static final ThreadLocal<Connection> current = new ThreadLocal<>();
}
