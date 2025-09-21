package vn.jitsu.bookingservice.application.port.outbound;

import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.BookingSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingSessionRepository {
    void save(BookingSession bookingSession);
    Optional<BookingSession> findById(Long id);
    void deleteById(Long id);
    Page<BookingSession> search(
            String name,
            String regionCode,
            LocalDate startDate,
            LocalDate endDate,
            int offset,
            int limit
    );
    List<Long> getAndUpdateExpiredSessions();
}
