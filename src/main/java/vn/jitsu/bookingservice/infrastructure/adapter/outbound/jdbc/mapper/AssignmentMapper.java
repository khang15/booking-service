package vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.mapper;

import vn.jitsu.bookingservice.domain.enums.AssignmentStatus;
import vn.jitsu.bookingservice.domain.model.Assignment;
import vn.jitsu.bookingservice.infrastructure.entity.AssignmentEntity;

public class AssignmentMapper {
    public static Assignment toDomain(AssignmentEntity e) {
        return new Assignment(
                e.getId(),
                e.getZone(),
                e.getTargetDate(),
                e.getTicketId(),
                AssignmentStatus.fromValue(e.getStatus())
        );
    }

    public static AssignmentEntity toEntity(Assignment d) {
        AssignmentEntity e = new AssignmentEntity();
        e.setId(d.getId());
        e.setTicketId(d.getTicketId());
        e.setStatus(d.getStatus().getValue());
        e.setZone(d.getZone());
        e.setTargetDate(d.getTargetDate());
        return e;
    }
}
