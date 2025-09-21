package vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.jitsu.bookingservice.application.port.outbound.TicketRepository;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.enums.BookingSessionStatus;
import vn.jitsu.bookingservice.domain.enums.TicketStatus;
import vn.jitsu.bookingservice.domain.model.Ticket;
import vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.mapper.TicketMapper;
import vn.jitsu.bookingservice.infrastructure.database.JdbcUtils;
import vn.jitsu.bookingservice.infrastructure.entity.TicketEntity;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TicketJdbcAdapter implements TicketRepository {
    private final DataSource ds;

    public TicketJdbcAdapter(DataSource dataSource) {
        this.ds = dataSource;
    }

    @Override
    public Ticket save(Ticket ticket) {
        TicketEntity e = TicketMapper.toEntity(ticket);
        String insertSql = """
            INSERT INTO tickets(session_id, zone, target_date, status, booked_by_driver_id, booked_at)
            VALUES(?,?,?,?,?,?)
        """;

        String updateSql = """
            UPDATE tickets
            SET session_id=?, zone=?, target_date=?, status=?, booked_by_driver_id=?, booked_at=?
            WHERE id=?
        """;

        try {
            Connection conn = ds.getConnection(); // lấy từ ThreadLocal nếu đang trong transaction
            try {
                if (e.getId() == null) {
                    // Insert
                    try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, e.getSessionId());
                        ps.setString(2, e.getZone());
                        ps.setDate(3, Date.valueOf(e.getTargetDate()));
                        ps.setInt(4, e.getStatus());

                        if (e.getBookedByDriverId() != null) {
                            ps.setLong(5, e.getBookedByDriverId());
                        } else {
                            ps.setNull(5, Types.BIGINT);
                        }

                        if (e.getBookedAt() != null) {
                            ps.setTimestamp(6, Timestamp.valueOf(e.getBookedAt()));
                        } else {
                            ps.setNull(6, Types.TIMESTAMP);
                        }

                        ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                long id = rs.getLong(1);
                                ticket = new Ticket(
                                        id,
                                        ticket.getSessionId(),
                                        ticket.getZone(),
                                        ticket.getStatus(),
                                        ticket.getTargetDate(),
                                        ticket.getBookedByDriverId(),
                                        ticket.getBookedAt()
                                );
                            }
                        }
                    }
                } else {
                    // Update
                    try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                        ps.setLong(1, e.getSessionId());
                        ps.setString(2, e.getZone());
                        ps.setDate(3, Date.valueOf(e.getTargetDate()));
                        ps.setInt(4, e.getStatus());

                        if (e.getBookedByDriverId() != null) {
                            ps.setLong(5, e.getBookedByDriverId());
                        } else {
                            ps.setNull(5, Types.BIGINT);
                        }

                        if (e.getBookedAt() != null) {
                            ps.setTimestamp(6, Timestamp.valueOf(e.getBookedAt()));
                        } else {
                            ps.setNull(6, Types.TIMESTAMP);
                        }

                        ps.setLong(7, e.getId());

                        ps.executeUpdate();
                    }
                }

                return ticket;
            } finally {
                JdbcUtils.closeIfNoTx(conn);
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Optional<Ticket> findById(Long id) {
        String sql = "SELECT * FROM tickets WHERE id = ?";
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        TicketEntity e = mapEntity(rs);
                        return Optional.of(TicketMapper.toDomain(e));
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }
        return Optional.empty();
    }

    @Override
    public List<Ticket> findAll() {
        String sql = "SELECT * FROM tickets";
        List<Ticket> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TicketEntity e = mapEntity(rs);
                    list.add(TicketMapper.toDomain(e));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }
        return list;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM tickets WHERE id = ?";
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }
    }

    @Override
    public Page<Ticket> findBySession(Long sessionId) {
        String sql = "SELECT * FROM tickets WHERE session_id = ? ORDER BY id LIMIT 20";
        List<Ticket> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, sessionId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        TicketEntity e = mapEntity(rs);
                        list.add(TicketMapper.toDomain(e));
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }
        return new Page<>(list, 0, 20, 1);
    }

    @Override
    public long countBookedByDriverInSession(Long sessionId, Long driverId) {
        String sql = """
        SELECT COUNT(*) FROM tickets
        WHERE session_id = ? AND booked_by_driver_id = ? AND status = 2
    """;
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, sessionId);
                ps.setLong(2, driverId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getLong(1);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }
        return 0;
    }

    @Override
    public List<Ticket> findAvailableTicketOfDriverInZone(Long driverId, String zone, LocalDate targetDate) {
        String sql = """
        SELECT * FROM tickets
        WHERE zone = ? AND target_date = ? AND status = 1
          AND (booked_by_driver_id IS NULL OR booked_by_driver_id = ?)
    """;
        List<Ticket> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, zone);
                ps.setDate(2, Date.valueOf(targetDate));
                ps.setLong(3, driverId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        TicketEntity e = mapEntity(rs);
                        list.add(TicketMapper.toDomain(e));
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }
        return list;
    }

    @Override
    public void setExpiredTicketBySessions(List<Long> sessionIds) {

        if (sessionIds == null || sessionIds.isEmpty()) {
            return;
        }

        Connection conn = null;

        try {
            conn = ds.getConnection();

            String upTicketSql = buildUpdateByIdsSql("tickets", "status", sessionIds.size(), "session_id");
            try (PreparedStatement ps = conn.prepareStatement(upTicketSql)) {
                int i = 1;
                ps.setInt(i++, TicketStatus.EXPIRED.getValue());
                for (Long sid : sessionIds) ps.setLong(i++, sid);
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new RuntimeException("expireSessionsAndTickets failed", e);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }
    }

    private TicketEntity mapEntity(ResultSet rs) throws SQLException {
        TicketEntity e = new TicketEntity();
        e.setId(rs.getLong("id"));
        e.setSessionId(rs.getLong("session_id"));
        e.setZone(rs.getString("zone"));
        e.setTargetDate(rs.getDate("target_date").toLocalDate());
        e.setStatus(rs.getShort("status"));
        long driverId = rs.getLong("booked_by_driver_id");
        if (!rs.wasNull()) e.setBookedByDriverId(driverId);
        e.setBookedAt(rs.getTimestamp("booked_at") != null ? rs.getTimestamp("booked_at").toLocalDateTime() : null);
        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        e.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return e;
    }

    private static String buildUpdateByIdsSql(String table, String field, int size, String idCol) {
        StringBuilder sb = new StringBuilder();
        sb.append("UPDATE ").append(table)
                .append(" SET ").append(field).append(" = ?, updated_at = NOW()")
                .append(" WHERE ").append(idCol).append(" IN (");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(',');
            sb.append('?');
        }
        sb.append(')');
        return sb.toString();
    }
}
