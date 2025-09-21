package vn.jitsu.bookingservice.application.port.inbound;

import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideBookTicketInput;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideBookTicketOutput;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideUnbookTicketInput;
import vn.jitsu.bookingservice.common.exception.NotFoundException;

public interface OverrideBookTicketUC {
    OverrideBookTicketOutput overrideBook(OverrideBookTicketInput input) throws NotFoundException;
    OverrideBookTicketOutput overrideUnbook(OverrideUnbookTicketInput input) throws NotFoundException;
}
