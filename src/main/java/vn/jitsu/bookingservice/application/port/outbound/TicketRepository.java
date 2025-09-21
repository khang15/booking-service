package vn.jitsu.bookingservice.application.port.outbound;

import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.Ticket;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TicketRepository {
    Ticket save(Ticket ticket);
    Optional<Ticket> findById(Long id);
    List<Ticket> findAll();
    void deleteById(Long id);
    Page<Ticket> findBySession(Long sessionId);
    long countBookedByDriverInSession(Long sessionId, Long driverId);
    List<Ticket> findAvailableTicketOfDriverInZone(Long driverId, String zone, LocalDate targetDate);
    void setExpiredTicketBySessions(List<Long> sessionIds);
}
