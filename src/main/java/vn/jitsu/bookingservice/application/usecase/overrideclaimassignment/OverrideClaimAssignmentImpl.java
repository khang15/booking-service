package vn.jitsu.bookingservice.application.usecase.overrideclaimassignment;

import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.port.inbound.OverrideClaimAssignmentUC;
import vn.jitsu.bookingservice.application.port.outbound.AssignmentRepository;
import vn.jitsu.bookingservice.application.port.outbound.DriverRepository;
import vn.jitsu.bookingservice.application.port.outbound.LockRepository;
import vn.jitsu.bookingservice.application.port.outbound.TicketRepository;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.domain.model.Assignment;
import vn.jitsu.bookingservice.domain.model.Ticket;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class OverrideClaimAssignmentImpl implements OverrideClaimAssignmentUC {

    private final AssignmentRepository assignmentRepo;
    private final TicketRepository ticketRepo;
    private final DriverRepository driverRepo;
    private final LockRepository lockRepo;

    @Override
    public OverrideClaimAssignmentOutput overrideClaim(OverrideClaimAssignmentInput input) throws NotFoundException {
        Long assignmentId = input.getAssignmentId();
        Long driverId = input.getTargetDriverId();

        Assignment a = assignmentRepo.findById(assignmentId).orElseThrow(() -> new NotFoundException("Assignment not found"));
//        driverRepo.findById(driverId).orElseThrow(() -> new NotFoundException("Driver not found"));


        List<Ticket> tickets = ticketRepo.findAvailableTicketOfDriverInZone(driverId, a.getZone(), a.getTargetDate());

        if (tickets.isEmpty()) {
            return new OverrideClaimAssignmentOutput(false, "No available ticket");
        }

        if (!lockRepo.acquireLock(a.buildLockKey())) {
            return new OverrideClaimAssignmentOutput(false, "Assignment is processing, please try again");
        }

        try {
            Ticket ticket = tickets.getFirst();
            a.overrideClaim(tickets.getFirst().getId());
            ticket.claim();

            Long oldTicketId = a.getTicketId();
            Optional<Ticket> optional = ticketRepo.findById(oldTicketId);
            if (optional.isPresent()) {
                Ticket oldTicket = optional.get();
                oldTicket.unclaim();
                ticketRepo.save(oldTicket);
            }

            assignmentRepo.save(a);
            ticketRepo.save(ticket);
        } finally {
            lockRepo.releaseLock(a.buildLockKey());
        }

        return new OverrideClaimAssignmentOutput(true, "Success");
    }

    @Override
    public OverrideClaimAssignmentOutput overrideUnClaim(OverrideClaimAssignmentInput input) throws NotFoundException {
        Long assignmentId = input.getAssignmentId();
        Long driverId = input.getTargetDriverId();

        Assignment a = assignmentRepo.findById(assignmentId).orElseThrow(() -> new NotFoundException("Assignment not found"));
//        driverRepo.findById(driverId).orElseThrow(() -> new NotFoundException("Driver not found"));

        if (!a.claimed()) {
            return new OverrideClaimAssignmentOutput(false, "Assignment is unclaimed");
        }

        if (!lockRepo.acquireLock(a.buildLockKey())) {
            return new OverrideClaimAssignmentOutput(false, "Assignment is processing, please try again");
        }

        try {
            Long usingTicketId = a.getTicketId();

            Optional<Ticket> optional = ticketRepo.findById(usingTicketId);

            if (optional.isPresent()) {
                Ticket ticket = optional.get();
                ticket.unclaim();
                ticketRepo.save(ticket);
            }

            a.removeTicket();
            assignmentRepo.save(a);
        } finally {
            lockRepo.releaseLock(a.buildLockKey());
        }

        return new OverrideClaimAssignmentOutput(true, "Success");
    }
}
