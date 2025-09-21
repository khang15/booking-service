package vn.jitsu.bookingservice.application.usecase.overridebookticket;

import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.port.inbound.OverrideBookTicketUC;
import vn.jitsu.bookingservice.application.port.outbound.AssignmentRepository;
import vn.jitsu.bookingservice.application.port.outbound.DriverRepository;
import vn.jitsu.bookingservice.application.port.outbound.LockRepository;
import vn.jitsu.bookingservice.application.port.outbound.TicketRepository;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.domain.model.Assignment;
import vn.jitsu.bookingservice.domain.model.Ticket;

@RequiredArgsConstructor
public class OverrideBookTicketImpl implements OverrideBookTicketUC {

    private final TicketRepository ticketRepo;
    private final DriverRepository driverRepo;
    private final AssignmentRepository assignmentRepo;
    private final LockRepository lockRepository;

    @Override
    public OverrideBookTicketOutput overrideBook(OverrideBookTicketInput input) throws NotFoundException {

        Long ticketId = input.getTicketId();
        Long driverId = input.getTargetDriverId();

        Ticket t = ticketRepo.findById(ticketId).orElseThrow(() -> new NotFoundException("Ticket not found"));
//        driverRepo.findById(driverId).orElseThrow(() -> new NotFoundException("Driver not found"));

        Assignment a = assignmentRepo.findByTicketId(ticketId).orElse(null);

        if (!lockRepository.acquireLock(t.buildLockKey())) {
            return new OverrideBookTicketOutput(false, "Ticket is processing, please try later");
        }

        try {
            t.overrideBook(driverId);
            ticketRepo.save(t);

            if (a != null) {
                a.removeTicket();
                assignmentRepo.save(a);
            }
        } finally {
            lockRepository.releaseLock(t.buildLockKey());
        }

        return new OverrideBookTicketOutput(true, "Ticket booked successfully");
    }

    @Override
    public OverrideBookTicketOutput overrideUnbook(OverrideUnbookTicketInput input) throws NotFoundException {

        Long ticketId = input.getTicketId();

        Ticket t = ticketRepo.findById(ticketId).orElseThrow(() -> new NotFoundException("Ticket not found"));
        Assignment a = assignmentRepo.findByTicketId(ticketId).orElse(null);

        if (!lockRepository.acquireLock(t.buildLockKey())) {
            return new OverrideBookTicketOutput(false, "Ticket is processing, please try later");
        }

        try {
            t.overrideUnbook();
            ticketRepo.save(t);

            if (a != null) {
                a.removeTicket();
                assignmentRepo.save(a);
            }
        } finally {
            lockRepository.releaseLock(t.buildLockKey());
        }

        return new OverrideBookTicketOutput(true, "Ticket unbooked successfully");
    }
}
