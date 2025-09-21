package vn.jitsu.bookingservice.application.usecase.cleanticket;

import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.port.inbound.CleanTicketUC;
import vn.jitsu.bookingservice.application.port.outbound.BookingSessionRepository;
import vn.jitsu.bookingservice.application.port.outbound.TicketRepository;

import java.util.List;

@RequiredArgsConstructor
public class CleanTicketImpl implements CleanTicketUC {

    private final BookingSessionRepository bookingSessionRepo;
    private final TicketRepository ticketRepo;

    @Override
    public void cleanTicket() {

        List<Long> expiredSessionIds = bookingSessionRepo.getAndUpdateExpiredSessions();

        if (expiredSessionIds.isEmpty()) {
            return;
        }

        ticketRepo.setExpiredTicketBySessions(expiredSessionIds);
    }
}
