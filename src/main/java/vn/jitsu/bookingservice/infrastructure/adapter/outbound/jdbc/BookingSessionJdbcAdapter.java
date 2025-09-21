package vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc;

import vn.jitsu.bookingservice.application.port.outbound.BookingSessionRepository;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.enums.BookingSessionStatus;
import vn.jitsu.bookingservice.domain.model.BookingSession;
import vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.mapper.BookingSessionMapper;
import vn.jitsu.bookingservice.infrastructure.database.JdbcUtils;
import vn.jitsu.bookingservice.infrastructure.entity.BookingSessionEntity;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class BookingSessionJdbcAdapter implements BookingSessionRepository {
    private final DataSource ds;

    public BookingSessionJdbcAdapter(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public void save(BookingSession bookingSession) {
        BookingSessionEntity e = BookingSessionMapper.toEntity(bookingSession);

        final String insertSql = """
        INSERT INTO booking_sessions(
            name, region_code, target_date,
            start_booking_time, end_booking_time,
            latest_cancellation_time, max_tickets_per_driver, session_type
        ) VALUES (?,?,?,?,?,?,?,?)
    """;

        final String updateSql = """
        UPDATE booking_sessions
        SET name=?,
            region_code=?,
            target_date=?,
            start_booking_time=?,
            end_booking_time=?,
            latest_cancellation_time=?,
            max_tickets_per_driver=?,
            session_type=?,
            updated_at=CURRENT_TIMESTAMP
        WHERE id=?
    """;

        String deleteMap = "DELETE FROM booking_sessions_drivers WHERE session_id = ?";
        String insertMap = "INSERT INTO booking_sessions_drivers(session_id, driver_id) VALUES(?, ?)";

        Connection conn = null;
        try {
            conn = ds.getConnection();

            if (e.getId() == null) {
                // --- INSERT ---
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    int i = 1;
                    ps.setString(i++, e.getName());
                    ps.setString(i++, e.getRegionCode());
                    ps.setDate(i++, java.sql.Date.valueOf(e.getTargetDate()));
                    ps.setTimestamp(i++, java.sql.Timestamp.valueOf(e.getStartBookingTime()));
                    ps.setTimestamp(i++, java.sql.Timestamp.valueOf(e.getEndBookingTime()));
                    ps.setTimestamp(i++, java.sql.Timestamp.valueOf(e.getLatestCancellationTime()));
                    ps.setInt(i++, e.getMaxTicketsPerDriver());
                    ps.setInt(i++, e.getSessionType());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) bookingSession.setId(rs.getLong(1));
                    }
                }
            } else {
                // --- UPDATE ---
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    int i = 1;
                    ps.setString(i++, e.getName());
                    ps.setString(i++, e.getRegionCode());
                    ps.setDate(i++, java.sql.Date.valueOf(e.getTargetDate()));
                    ps.setTimestamp(i++, java.sql.Timestamp.valueOf(e.getStartBookingTime()));
                    ps.setTimestamp(i++, java.sql.Timestamp.valueOf(e.getEndBookingTime()));
                    ps.setTimestamp(i++, java.sql.Timestamp.valueOf(e.getLatestCancellationTime()));
                    ps.setInt(i++, e.getMaxTicketsPerDriver());
                    ps.setInt(i++, e.getSessionType());
                    ps.setLong(i++, e.getId());

                    ps.executeUpdate();
                }
            }

            // 2) sync mapping table nếu limit
            if (bookingSession.isLimit()) {
                Long sid = bookingSession.getId();
                try (PreparedStatement del = conn.prepareStatement(deleteMap)) {
                    del.setLong(1, sid);
                    del.executeUpdate();
                }
                Set<Long> targetIds = bookingSession.getTargetDriverIds();
                if (targetIds != null && !targetIds.isEmpty()) {
                    try (PreparedStatement ins = conn.prepareStatement(insertMap)) {
                        for (Long did : targetIds) {
                            ins.setLong(1, sid);
                            ins.setLong(2, did);
                            ins.addBatch();
                        }
                        ins.executeBatch();
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Optional<BookingSession> findById(Long id) {
        String sql = "SELECT * FROM booking_sessions WHERE id = ?";
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    BookingSessionEntity e = mapEntity(rs);

                    if (e.getSessionType() == 0) {
                        return Optional.of(BookingSessionMapper.toDomain(e, Set.of()));
                    } else {
                        Set<Long> drivers = fetchTargetDriverIds(conn, id);
                        return Optional.of(BookingSessionMapper.toDomain(e, drivers));
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }

    }

    @Override
    public void deleteById(Long id) {
        String delMap = "DELETE FROM booking_sessions_drivers WHERE session_id = ?";
        String delSes = "DELETE FROM booking_sessions WHERE id = ?";
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps1 = conn.prepareStatement(delMap)) {
                ps1.setLong(1, id);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(delSes)) {
                ps2.setLong(1, id);
                ps2.executeUpdate();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Page<BookingSession> search(String name, String regionCode,
                                       LocalDate startDate, LocalDate endDate,
                                       int offset, int limit) {
        StringBuilder sb = new StringBuilder("SELECT * FROM booking_sessions WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (name != null && !name.isBlank()) { sb.append(" AND name LIKE ?"); params.add("%"+name+"%"); }
        if (regionCode != null && !regionCode.isBlank()) { sb.append(" AND region_code = ?"); params.add(regionCode); }
        if (startDate != null) { sb.append(" AND target_date >= ?"); params.add(java.sql.Date.valueOf(startDate)); }
        if (endDate != null) { sb.append(" AND target_date <= ?"); params.add(java.sql.Date.valueOf(endDate)); }

        String countSql = "SELECT COUNT(*) FROM (" + sb + ") AS c";
        sb.append(" ORDER BY target_date DESC, id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        Connection conn = null;
        try {
            conn = ds.getConnection();

            // total count
            int total;
            try (PreparedStatement cps = conn.prepareStatement(countSql)) {
                for (int i = 0; i < params.size() - 2; i++) cps.setObject(i + 1, params.get(i));
                try (ResultSet rs = cps.executeQuery()) { rs.next(); total = rs.getInt(1); }
            }

            // fetch sessions
            List<BookingSessionEntity> entities = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
                for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) entities.add(mapEntity(rs));
                }
            }

            List<BookingSession> content = new ArrayList<>();
            for (BookingSessionEntity e : entities) {
                content.add(BookingSessionMapper.toDomain(e, Set.of())); // search: không load drivers
            }

            Integer nextPage = (offset + limit) < total ? (offset / limit) + 1 : null;
            return new Page<>(content, offset / limit, limit, nextPage);
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public List<Long> getAndUpdateExpiredSessions() {

        List<Long> ids = new ArrayList<>();

        Connection conn = null;

        String sql = """
            SELECT id
            FROM booking_sessions
            WHERE status != 2 AND end_booking_time < (NOW() - INTERVAL 5 MINUTE)
        """;
        try {

            conn = ds.getConnection();

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ids.add(rs.getLong("id"));
                }
            } catch (SQLException ex) {
                throw new RuntimeException("Error querying expired session ids", ex);
            }

            if (ids.isEmpty()) {
                conn.commit();
                return ids;
            }

            final int BATCH = 100;
            int from = 0;
            while (from < ids.size()) {
                int to = Math.min(from + BATCH, ids.size());
                List<Long> chunk = ids.subList(from, to);

                String upSql = buildUpdateByIdsSql(chunk.size());
                try (PreparedStatement up = conn.prepareStatement(upSql)) {
                    int i = 1;
                    up.setShort(i++, BookingSessionStatus.EXPIRED.getValue());
                    for (Long id : chunk) up.setLong(i++, id);
                    up.executeUpdate();
                }

                from = to;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }

        return ids;
    }

    private Set<Long> fetchTargetDriverIds(Connection conn, Long sessionId) throws SQLException {
        String sql = "SELECT driver_id FROM booking_sessions_drivers WHERE session_id = ?";
        Set<Long> set = new HashSet<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(rs.getLong(1));
            }
        }
        return set;
    }

    private BookingSessionEntity mapEntity(ResultSet rs) throws SQLException {
        BookingSessionEntity e = new BookingSessionEntity();
        e.setId(rs.getLong("id"));
        e.setName(rs.getString("name"));
        e.setRegionCode(rs.getString("region_code"));
        e.setTargetDate(rs.getDate("target_date").toLocalDate());
        e.setStartBookingTime(rs.getTimestamp("start_booking_time").toLocalDateTime());
        e.setEndBookingTime(rs.getTimestamp("end_booking_time").toLocalDateTime());
        e.setLatestCancellationTime(rs.getTimestamp("latest_cancellation_time").toLocalDateTime());
        e.setMaxTicketsPerDriver(rs.getInt("max_tickets_per_driver"));
        e.setSessionType(rs.getShort("session_type"));
        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        e.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return e;
    }

    private static String buildUpdateByIdsSql(int size) {
        StringBuilder sb = new StringBuilder();
        sb.append("UPDATE booking_sessions SET status = ?, updated_at = NOW() WHERE id IN (");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(',');
            sb.append('?');
        }
        sb.append(')');
        return sb.toString();
    }
}
