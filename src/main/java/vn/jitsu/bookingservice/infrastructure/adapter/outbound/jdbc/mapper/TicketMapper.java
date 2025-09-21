package vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.mapper;

import vn.jitsu.bookingservice.domain.enums.TicketStatus;
import vn.jitsu.bookingservice.domain.model.Ticket;
import vn.jitsu.bookingservice.infrastructure.entity.TicketEntity;

public class TicketMapper {
    public static Ticket toDomain(TicketEntity e) {
        return new Ticket(
                e.getId(),
                e.getSessionId(),
                e.getZone(),
                TicketStatus.fromValue(e.getStatus()),
                e.getTargetDate(),
                e.getBookedByDriverId(),
                e.getBookedAt()
        );
    }

    public static TicketEntity toEntity(Ticket d) {
        TicketEntity e = new TicketEntity();
        e.setId(d.getId());
        e.setSessionId(d.getSessionId());
        e.setZone(d.getZone());
        e.setTargetDate(d.getTargetDate());
        e.setStatus(d.getStatus().getValue());
        e.setBookedByDriverId(d.getBookedByDriverId());
        e.setBookedAt(d.getBookedAt());
        return e;
    }
}
