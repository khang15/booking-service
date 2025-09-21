package vn.jitsu.bookingservice.application.usecase.managesession;

import vn.jitsu.bookingservice.application.port.inbound.ManageSessionUC;
import vn.jitsu.bookingservice.application.port.outbound.BookingSessionRepository;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.domain.enums.BookingSessionType;
import vn.jitsu.bookingservice.domain.model.BookingSession;

public class ManageSessionImpl implements ManageSessionUC {

    private final BookingSessionRepository bookingSessionRepository;

    public ManageSessionImpl(BookingSessionRepository bookingSessionRepository) {
        this.bookingSessionRepository = bookingSessionRepository;
    }

    @Override
    public void create(CreateBookingSessionInput input) {
        bookingSessionRepository.save(inputToModel(input));
    }

    @Override
    public void update(UpdateSessionInput input) throws NotFoundException {
        BookingSession s = bookingSessionRepository.findById(input.getId()).orElseThrow(() -> new NotFoundException("Not found session"));

        BookingSession update = new BookingSession(
                input.getRegionCode(),
                input.getName(),
                input.getTargetDate(),
                input.getTargetDriverIds(),
                input.getStartBookingTime(),
                input.getEndBookingTime(),
                input.getLatestCancellationTime(),
                input.getMaxTicketsPerDriver(),
                BookingSessionType.fromValue(input.getSessionType())
        );

        update.setId(s.getId());

        bookingSessionRepository.save(update);
    }

    @Override
    public void delete(Long id) throws NotFoundException {
        bookingSessionRepository.findById(id).orElseThrow(() -> new NotFoundException("Not found session"));
        bookingSessionRepository.deleteById(id);
    }

    private static BookingSession inputToModel(CreateBookingSessionInput input) {

        return new BookingSession(
                input.getId(),
                input.getRegionCode(),
                input.getName(),
                input.getTargetDate(),
                input.getTargetDriverIds(),
                input.getStartBookingTime(),
                input.getEndBookingTime(),
                input.getLatestCancellationTime(),
                input.getMaxTicketsPerDriver(),
                BookingSessionType.fromValue(input.getSessionType())
        );
    }
}
