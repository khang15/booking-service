package vn.jitsu.bookingservice.application.port.inbound;

import vn.jitsu.bookingservice.application.usecase.getsession.SearchSessionInput;
import vn.jitsu.bookingservice.common.exception.InvalidInputException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.BookingSession;

public interface GetSessionUC {
    Page<BookingSession> getListSession(SearchSessionInput input);
    BookingSession getSession(Long sessionId) throws InvalidInputException, NotFoundException;
}
