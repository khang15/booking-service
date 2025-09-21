package vn.jitsu.bookingservice.infrastructure.database;

import java.sql.Connection;
import java.sql.SQLException;

public class JdbcUtils {
    public static java.time.LocalDateTime toLocalDateTime(java.sql.Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }
    public static java.sql.Timestamp toTimestamp(java.time.LocalDateTime ldt) {
        return ldt != null ? java.sql.Timestamp.valueOf(ldt) : null;
    }
    public static java.sql.Date toDate(java.time.LocalDate d) {
        return d != null ? java.sql.Date.valueOf(d) : null;
    }

    public static void closeIfNoTx(Connection conn) {
        if (TxContext.current.get() == null && conn != null) {
            try { conn.close(); } catch (SQLException ignore) {}
        }
    }
}
