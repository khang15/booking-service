package vn.jitsu.bookingservice.application.usecase.bookticket;

import vn.jitsu.bookingservice.application.port.inbound.BookTicketUC;
import vn.jitsu.bookingservice.application.port.outbound.BookingSessionRepository;
import vn.jitsu.bookingservice.application.port.outbound.LockRepository;
import vn.jitsu.bookingservice.application.port.outbound.TicketRepository;
import vn.jitsu.bookingservice.common.exception.BookingNotAllowedException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.domain.model.BookingSession;
import vn.jitsu.bookingservice.domain.model.Ticket;

public class BookTicketImpl implements BookTicketUC {

    private final TicketRepository ticketRepository;
    private final BookingSessionRepository bookingSessionRepository;
    private final LockRepository lockRepository;

    public BookTicketImpl(TicketRepository ticketRepository, BookingSessionRepository bookingSessionRepository, LockRepository lockRepository) {
        this.ticketRepository = ticketRepository;
        this.bookingSessionRepository = bookingSessionRepository;
        this.lockRepository = lockRepository;
    }

    @Override
    public BookTicketOutput bookTicket(BookTicketInput input) throws NotFoundException, BookingNotAllowedException {
        Ticket t = ticketRepository.findById(input.getTicketId()).orElseThrow(() -> new NotFoundException("ticket not found"));
        BookingSession s = bookingSessionRepository.findById(t.getSessionId()).orElseThrow(() -> new NotFoundException("session not found"));

        Long driverId = input.getDriverId();

        if (!t.availableTicket()) {
            return new BookTicketOutput(false, "Ticket already booked");
        }

        if (!s.inBookingTime()) {
            return new BookTicketOutput(false, "Booking not allowed at this time");
        }

        if (!s.isPermitDriver(driverId))
            return new BookTicketOutput(false, "Driver not allowed for this session");

        long already = ticketRepository.countBookedByDriverInSession(s.getId(), driverId);
        if (already >= s.getMaxTicketsPerDriver())
            return new BookTicketOutput(false, "Max tickets per driver reached");


        if (!lockRepository.acquireLock(t.buildLockKey())) {
            throw new BookingNotAllowedException("Ticket is currently being processed, please retry later");
        }

        try {
            t.bookedBy(driverId);
            ticketRepository.save(t);

            return new BookTicketOutput(true, "Success");
        } finally {
            lockRepository.releaseLock(t.buildLockKey());
        }
    }

    @Override
    public BookTicketOutput unbookTicket(BookTicketInput input) throws NotFoundException {

        Long ticketId = input.getTicketId();
        Long driverId = input.getDriverId();

        Ticket t = ticketRepository.findById(ticketId).orElseThrow(() -> new NotFoundException("ticket not found"));
        BookingSession s = bookingSessionRepository.findById(t.getSessionId()).orElseThrow(() -> new NotFoundException("session not found"));

        if (!s.inCancellationTime())
            return new BookTicketOutput(false, "Past latest cancellation time");

        if (t.availableTicket()) return new BookTicketOutput(false, "Ticket is still available");

        if (!t.ownTicket(driverId))
            return new BookTicketOutput(false, "Driver not allowed for this ticket");

        if (!lockRepository.acquireLock(t.buildLockKey())) {
            return new BookTicketOutput(false, "Ticket is currently being processed");
        }

        try {
            t.unbooked();
            ticketRepository.save(t);
        } finally {
            lockRepository.releaseLock(t.buildLockKey());
        }


        return new BookTicketOutput(true, "Ticket unbooked");
    }
}
