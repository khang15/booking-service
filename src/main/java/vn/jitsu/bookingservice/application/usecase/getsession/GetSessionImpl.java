package vn.jitsu.bookingservice.application.usecase.getsession;

import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.port.inbound.GetSessionUC;
import vn.jitsu.bookingservice.application.port.outbound.BookingSessionRepository;
import vn.jitsu.bookingservice.common.exception.InvalidInputException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.BookingSession;

import java.util.Optional;

@RequiredArgsConstructor
public class GetSessionImpl implements GetSessionUC {

    private final BookingSessionRepository bookingSessionRepository;

    @Override
    public Page<BookingSession> getListSession(SearchSessionInput input) {
        return bookingSessionRepository.search(
                input.getName(),
                input.getRegionCode(),
                input.getStartDate(),
                input.getEndDate(),
                input.getPage(),
                input.getSize()
        );
    }

    @Override
    public BookingSession getSession(Long sessionId) throws InvalidInputException, NotFoundException {

        if (sessionId == null) {
            throw new InvalidInputException("Invalid sessionId");
        }

        Optional<BookingSession> bookingSessionOptional = bookingSessionRepository.findById(sessionId);

        if (bookingSessionOptional.isEmpty()) {
            throw new NotFoundException("Can not find BookingSession with id=" + sessionId);
        }

        return bookingSessionOptional.get();
    }
}
