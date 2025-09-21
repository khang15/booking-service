package vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.mapper;

import vn.jitsu.bookingservice.domain.enums.BookingSessionType;
import vn.jitsu.bookingservice.domain.model.BookingSession;
import vn.jitsu.bookingservice.infrastructure.entity.BookingSessionEntity;

import java.util.Set;

public class BookingSessionMapper {
    public static BookingSession toDomain(BookingSessionEntity e, Set<Long> targetDriverIds) {
        return new BookingSession(
                e.getId(),
                e.getRegionCode(),
                e.getName(),
                e.getTargetDate(),
                (e.getSessionType() == 0) ? Set.of() : targetDriverIds, // open thì bỏ qua targetDriverIds
                e.getStartBookingTime(),
                e.getEndBookingTime(),
                e.getLatestCancellationTime(),
                e.getMaxTicketsPerDriver(),
                BookingSessionType.fromValue(e.getSessionType())
        );
    }

    public static BookingSessionEntity toEntity(BookingSession d) {
        BookingSessionEntity e = new BookingSessionEntity();
        e.setId(d.getId());
        e.setRegionCode(d.getRegionCode());
        e.setName(d.getName());
        e.setTargetDate(d.getTargetDate());
        e.setStartBookingTime(d.getStartBookingTime());
        e.setEndBookingTime(d.getEndBookingTime());
        e.setLatestCancellationTime(d.getLatestCancellationTime());
        e.setMaxTicketsPerDriver(d.getMaxTicketsPerDriver());
        e.setSessionType(d.getSessionType().getValue());
        return e;
    }
}
