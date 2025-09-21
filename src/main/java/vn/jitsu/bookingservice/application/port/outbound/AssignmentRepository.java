package vn.jitsu.bookingservice.application.port.outbound;

import vn.jitsu.bookingservice.domain.model.Assignment;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository {
    Assignment save(Assignment assignment);
    Optional<Assignment> findById(Long id);
    List<Assignment> findAll();
    Optional<Assignment> findByTicketId(Long ticketId);
}
