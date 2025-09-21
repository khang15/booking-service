package vn.jitsu.bookingservice.infrastructure.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class ProxyDatasource implements DataSource {

    private final DataSource target;

    public ProxyDatasource(DataSource target) {
        this.target = target;
    }

    @Override
    public Connection getConnection() throws SQLException {
        Connection txConn = TxContext.current.get();
        if (txConn != null) return txConn;
        return target.getConnection();
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return target.getConnection(username, password);
    }


    @Override public <T> T unwrap(Class<T> iface) throws SQLException { return target.unwrap(iface); }
    @Override public boolean isWrapperFor(Class<?> iface) throws SQLException { return target.isWrapperFor(iface); }
    @Override public java.io.PrintWriter getLogWriter() throws SQLException { return target.getLogWriter(); }
    @Override public void setLogWriter(java.io.PrintWriter out) throws SQLException { target.setLogWriter(out); }
    @Override public void setLoginTimeout(int seconds) throws SQLException { target.setLoginTimeout(seconds); }
    @Override public int getLoginTimeout() throws SQLException { return target.getLoginTimeout(); }
    @Override public java.util.logging.Logger getParentLogger() {
        try { return target.getParentLogger(); }
        catch (Exception e) { throw new RuntimeException(e); }
    }
}
