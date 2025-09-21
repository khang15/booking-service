package vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc;

import vn.jitsu.bookingservice.application.port.outbound.AssignmentRepository;
import vn.jitsu.bookingservice.domain.model.Assignment;
import vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.mapper.AssignmentMapper;
import vn.jitsu.bookingservice.infrastructure.database.JdbcUtils;
import vn.jitsu.bookingservice.infrastructure.entity.AssignmentEntity;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AssignmentJdbcAdapter implements AssignmentRepository {

    private final DataSource ds;

    public AssignmentJdbcAdapter(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public Assignment save(Assignment assignment) {
        AssignmentEntity e = AssignmentMapper.toEntity(assignment);

        final String insertSql = """
        INSERT INTO assignments(ticket_id, status, zone, target_date)
        VALUES (?, ?, ?, ?)
    """;

        final String updateSql = """
        UPDATE assignments
        SET ticket_id = ?,
            status    = ?,
            zone      = ?,
            target_date = ?
        WHERE id = ?
    """;

        Connection conn = null;
        try {
            conn = ds.getConnection();

            if (e.getId() == null) {
                // --- INSERT ---
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    int i = 1;
                    if (e.getTicketId() != null) ps.setLong(i++, e.getTicketId());
                    else ps.setNull(i++, Types.BIGINT);
                    ps.setInt(i++, e.getStatus());
                    ps.setString(i++, e.getZone());
                    ps.setDate(i++, java.sql.Date.valueOf(e.getTargetDate()));

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            assignment.setId(rs.getLong(1));
                        }
                    }
                }
            } else {
                // --- UPDATE ---
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    int i = 1;
                    if (e.getTicketId() != null) ps.setLong(i++, e.getTicketId());
                    else ps.setNull(i++, Types.BIGINT);
                    ps.setInt(i++, e.getStatus());
                    ps.setString(i++, e.getZone());
                    ps.setDate(i++, java.sql.Date.valueOf(e.getTargetDate()));
                    ps.setLong(i++, e.getId());

                    int rows = ps.executeUpdate();
                    if (rows == 0) {
                        throw new RuntimeException("Assignment id=" + e.getId() + " not found for update");
                    }
                }
            }

            return assignment;
        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new RuntimeException("Assignment already exists for ticket_id=" + e.getTicketId(), dup);
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        } finally {
            JdbcUtils.closeIfNoTx(conn);
        }
    }

    @Override
    public Optional<Assignment> findById(Long id) {
        String sql = "SELECT * FROM assignments WHERE id = ?";
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        AssignmentEntity e = mapEntity(rs);
                        return Optional.of(AssignmentMapper.toDomain(e));
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return Optional.empty();
    }

    @Override
    public List<Assignment> findAll() {
        String sql = "SELECT * FROM assignments ORDER BY id DESC";
        List<Assignment> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AssignmentEntity e = mapEntity(rs);
                    list.add(AssignmentMapper.toDomain(e));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return list;
    }

    @Override
    public Optional<Assignment> findByTicketId(Long ticketId) {
        String sql = "SELECT * FROM assignments WHERE ticket_id = ?";
        Connection conn = null;
        try {
            conn = ds.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, ticketId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        AssignmentEntity e = mapEntity(rs);
                        return Optional.of(AssignmentMapper.toDomain(e));
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return Optional.empty();
    }

    private AssignmentEntity mapEntity(ResultSet rs) throws SQLException {
        AssignmentEntity e = new AssignmentEntity();
        e.setId(rs.getLong("id"));
        e.setTicketId(rs.getLong("ticket_id"));
        e.setTargetDate(rs.getDate("target_date").toLocalDate());
        e.setStatus(rs.getShort("status"));
        e.setZone(rs.getString("zone"));
        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        e.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return e;
    }
}
