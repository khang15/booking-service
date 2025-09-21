package vn.jitsu.bookingservice.infrastructure.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class TransactionManager {
    private final DataSource target;

    public TransactionManager(DataSource target) {
        this.target = target;
    }

    public void begin() throws SQLException {
        if (TxContext.current.get() != null) throw new IllegalStateException("Tx already started");
        Connection conn = target.getConnection();
        conn.setAutoCommit(false);
        TxContext.current.set(conn);
    }

    public void commit() throws SQLException {
        Connection conn = TxContext.current.get();
        if (conn == null) throw new IllegalStateException("No tx");
        try {
            conn.commit();
        } finally {
            conn.close();
            TxContext.current.remove();
        }
    }

    public void rollback() throws SQLException {
        Connection conn = TxContext.current.get();
        if (conn == null) throw new IllegalStateException("No tx");
        try {
            conn.rollback();
        } finally {
            conn.close();
            TxContext.current.remove();
        }
    }

    public <T, E extends Exception> T runInTxThrowing(TransactionCallbackE<T, E> action) throws E {
        try {
            begin();
            try {
                T result = action.doInTransaction();
                commit();
                return result;
            } catch (Exception e) {
                rollback();
                @SuppressWarnings("unchecked")
                E ex = (E) e;
                throw ex;
            } catch (Error err) {
                rollback();
                throw err;
            }
        } catch (SQLException sql) {
            throw new RuntimeException(sql);
        }
    }


    public <T> T runInTx(TransactionCallback<T> action) {
        try {
            begin();
            try {
                T result = action.doInTransaction();
                commit();
                return result;
            } catch (Exception e) {
                rollback();
                throw e;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
