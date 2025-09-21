package vn.jitsu.bookingservice.application.usecase.manageticket;

import vn.jitsu.bookingservice.application.port.inbound.ManageTicketUC;
import vn.jitsu.bookingservice.application.port.outbound.BookingSessionRepository;
import vn.jitsu.bookingservice.application.port.outbound.TicketRepository;
import vn.jitsu.bookingservice.common.exception.ActionNotAllowedException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.domain.model.Ticket;

public class ManageTicketImpl implements ManageTicketUC {

    private final TicketRepository ticketRepo;
    private final BookingSessionRepository sessionRepo;

    public ManageTicketImpl(TicketRepository ticketRepo, BookingSessionRepository sessionRepo) {
        this.ticketRepo = ticketRepo;
        this.sessionRepo = sessionRepo;
    }


    @Override
    public void create(CreateTicketInput input) throws NotFoundException {

        sessionRepo.findById(input.getSessionId()).orElseThrow(() -> new NotFoundException("Invalid sessionId"));

        Ticket t = new Ticket(
                input.getSessionId(),
                input.getZone(),
                input.getTargetDate()
        );

        ticketRepo.save(t);
    }

    @Override
    public void delete(Long ticketId) throws NotFoundException, ActionNotAllowedException {
        Ticket t = ticketRepo.findById(ticketId).orElseThrow(() -> new NotFoundException("Not found ticket"));

        if (!t.availableTicket()) {
            throw new ActionNotAllowedException("Ticket is booked or used to claim");
        }

        ticketRepo.deleteById(ticketId);
    }
}
