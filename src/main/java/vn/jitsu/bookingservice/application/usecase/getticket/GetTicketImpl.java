package vn.jitsu.bookingservice.application.usecase.getticket;

import vn.jitsu.bookingservice.application.port.inbound.GetTicketUC;
import vn.jitsu.bookingservice.application.port.outbound.TicketRepository;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.Ticket;

public class GetTicketImpl implements GetTicketUC {

    private final TicketRepository ticketRepository;

    public GetTicketImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public Page<Ticket> getBySession(Long sessionId) {
        return ticketRepository.findBySession(sessionId);
    }

    @Override
    public Ticket getById(Long id) throws NotFoundException {
        return ticketRepository.findById(id).orElseThrow(() -> new NotFoundException("Not found ticket id=" + id));
    }
}
