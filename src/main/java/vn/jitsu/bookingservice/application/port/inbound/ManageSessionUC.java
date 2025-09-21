package vn.jitsu.bookingservice.application.port.inbound;

import vn.jitsu.bookingservice.application.usecase.managesession.CreateBookingSessionInput;
import vn.jitsu.bookingservice.application.usecase.managesession.UpdateSessionInput;
import vn.jitsu.bookingservice.common.exception.NotFoundException;

public interface ManageSessionUC {
    void create(CreateBookingSessionInput input);
    void update(UpdateSessionInput input) throws NotFoundException;
    void delete(Long id) throws NotFoundException;
}
