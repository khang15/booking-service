package vn.jitsu.bookingservice.application.port.inbound;

import vn.jitsu.bookingservice.application.usecase.manageticket.CreateTicketInput;
import vn.jitsu.bookingservice.common.exception.ActionNotAllowedException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;

public interface ManageTicketUC {
    void create(CreateTicketInput input) throws NotFoundException;
    void delete(Long ticketId) throws NotFoundException, ActionNotAllowedException;
}
