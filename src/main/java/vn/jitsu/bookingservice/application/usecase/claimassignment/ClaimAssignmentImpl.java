package vn.jitsu.bookingservice.application.usecase.claimassignment;

import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.port.inbound.ClaimAssignmentUC;
import vn.jitsu.bookingservice.application.port.outbound.AssignmentRepository;
import vn.jitsu.bookingservice.application.port.outbound.LockRepository;
import vn.jitsu.bookingservice.application.port.outbound.TicketRepository;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.domain.model.Assignment;
import vn.jitsu.bookingservice.domain.model.Ticket;

import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
public class ClaimAssignmentImpl implements ClaimAssignmentUC {

    private final AssignmentRepository assignmentRepo;
    private final TicketRepository ticketRepo;
    private final LockRepository lockRepository;

    @Override
    public ClaimAssignmentOutput claim(ClaimAssignmentInput input) throws NotFoundException {

        Long assignmentId = input.getAssignmentId();
        Long driverId = input.getDriverId();

        Assignment a = assignmentRepo.findById(assignmentId).orElseThrow(() -> new NotFoundException("assignment not found"));

        if (a.claimed()) {
            return new ClaimAssignmentOutput(false, "Assignment is already claimed");
        }

        // Get valid ticket of driver:
        // + status = booked
        // + same zone
        // + same target date
        List<Ticket> tickets = ticketRepo.findAvailableTicketOfDriverInZone(driverId, a.getZone(), a.getTargetDate());

        if (tickets.isEmpty()) {
            return new ClaimAssignmentOutput(false, "Driver does not have any valid tickets");
        }

        Ticket ticket = tickets.getFirst();

        if (!lockRepository.acquireLock(a.buildLockKey())) {
            return new ClaimAssignmentOutput(false, "Assignment is processing, please try later");
        }

        try {
            a.useTicketToClaim(ticket.getId());
            assignmentRepo.save(a);

            ticket.claim();
            ticketRepo.save(ticket);

            return new ClaimAssignmentOutput(true, "Assignment claimed");
        } finally {
            lockRepository.releaseLock(a.buildLockKey());
        }

    }

    @Override
    public ClaimAssignmentOutput unclaim(ClaimAssignmentInput input) throws NotFoundException {

        Long assignmentId = input.getAssignmentId();
        Long driverId = input.getDriverId();

        Assignment a = assignmentRepo.findById(assignmentId).orElseThrow(() -> new NotFoundException("assignment not found"));

        if (!a.claimed()) {
            return new ClaimAssignmentOutput(false, "Assignment is unclaimed");
        }

        Ticket ticket = ticketRepo.findById(a.getTicketId()).orElseThrow(() -> new NotFoundException("ticket not found"));

        if (!Objects.equals(ticket.getBookedByDriverId(), driverId)) {
            return new ClaimAssignmentOutput(false, "Assignment does not belong to the driver");
        }

        if (!lockRepository.acquireLock(a.buildLockKey())) {
            return new ClaimAssignmentOutput(false, "Assignment is processing, please try later");
        }

        try {
            a.unclaim(ticket.getId());
            assignmentRepo.save(a);
        } finally {
            lockRepository.releaseLock(a.buildLockKey());
        }

        return new ClaimAssignmentOutput(true, "Assignment unclaimed");
    }
}
