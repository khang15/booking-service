package vn.jitsu.bookingservice.application.port.inbound;

import vn.jitsu.bookingservice.application.usecase.bookticket.BookTicketInput;
import vn.jitsu.bookingservice.application.usecase.bookticket.BookTicketOutput;
import vn.jitsu.bookingservice.common.exception.BookingNotAllowedException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;

public interface BookTicketUC {
    BookTicketOutput bookTicket(BookTicketInput input) throws NotFoundException, BookingNotAllowedException;
    BookTicketOutput unbookTicket(BookTicketInput input) throws IllegalAccessException, NotFoundException;
}
