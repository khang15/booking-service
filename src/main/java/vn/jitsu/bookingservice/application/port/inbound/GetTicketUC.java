package vn.jitsu.bookingservice.application.port.inbound;

import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.Ticket;

public interface GetTicketUC {
    Page<Ticket> getBySession(Long sessionId);
    Ticket getById(Long id) throws NotFoundException;
}
