package vn.jitsu.bookingservice.application.facade;

import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.port.inbound.GetSessionUC;
import vn.jitsu.bookingservice.application.port.inbound.ManageSessionUC;
import vn.jitsu.bookingservice.application.usecase.getsession.SearchSessionInput;
import vn.jitsu.bookingservice.application.usecase.managesession.CreateBookingSessionInput;
import vn.jitsu.bookingservice.application.usecase.managesession.UpdateSessionInput;
import vn.jitsu.bookingservice.common.exception.InvalidInputException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.BookingSession;
import vn.jitsu.bookingservice.infrastructure.database.TransactionManager;

@RequiredArgsConstructor
public class SessionFacade {
    private final TransactionManager txManager;
    private final GetSessionUC getSessionUC;
    private final ManageSessionUC manageSessionUC;

    public Page<BookingSession> getListSession(SearchSessionInput input) {
        return getSessionUC.getListSession(input);
    }

    public BookingSession getSession(Long sessionId)
            throws InvalidInputException, NotFoundException {
        return getSessionUC.getSession(sessionId);
    }


    public void create(CreateBookingSessionInput input) throws Exception {
        txManager.runInTxThrowing(() -> {
            manageSessionUC.create(input);
            return null;
        });
    }

    public void update(UpdateSessionInput input) throws NotFoundException {
        txManager.runInTxThrowing(() -> {
            manageSessionUC.update(input);
            return null;
        });
    }

    public void delete(Long id) throws NotFoundException {
        txManager.runInTxThrowing(() -> {
            manageSessionUC.delete(id);
            return null;
        });
    }
}
