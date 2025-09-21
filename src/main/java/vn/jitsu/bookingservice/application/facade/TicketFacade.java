package vn.jitsu.bookingservice.application.facade;

import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.port.inbound.*;
import vn.jitsu.bookingservice.application.usecase.bookticket.BookTicketInput;
import vn.jitsu.bookingservice.application.usecase.bookticket.BookTicketOutput;
import vn.jitsu.bookingservice.application.usecase.manageticket.CreateTicketInput;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideBookTicketInput;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideBookTicketOutput;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideUnbookTicketInput;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.Ticket;
import vn.jitsu.bookingservice.infrastructure.database.TransactionManager;

@RequiredArgsConstructor
public class TicketFacade {
    private final TransactionManager txManager;
    private final BookTicketUC bookTicketUC;
    private final GetTicketUC getTicketUC;
    private final ManageTicketUC manageTicketUC;
    private final OverrideBookTicketUC overrideBookTicketUC;
    private final CleanTicketUC cleanTicketUC;

    public Page<Ticket> getBySession(Long sessionId) {
        return getTicketUC.getBySession(sessionId);
    }

    public Ticket getById(Long id) throws NotFoundException {
        return getTicketUC.getById(id);
    }

    public void create(CreateTicketInput input) throws NotFoundException {
        txManager.runInTxThrowing(() -> {
            manageTicketUC.create(input);
            return null;
        });
    }

    public void delete(Long ticketId) throws Exception {
        txManager.runInTxThrowing(() -> {
            manageTicketUC.delete(ticketId);
            return null;
        });
    }

    public BookTicketOutput bookTicket(BookTicketInput input)
            throws Exception {
        return txManager.runInTxThrowing(() -> bookTicketUC.bookTicket(input));
    }

    public BookTicketOutput unbookTicket(BookTicketInput input)
            throws Exception {
        return txManager.runInTxThrowing(() -> bookTicketUC.unbookTicket(input));
    }

    public OverrideBookTicketOutput overrideBook(OverrideBookTicketInput input)
            throws NotFoundException {
        return txManager.runInTxThrowing(() -> overrideBookTicketUC.overrideBook(input));
    }

    public OverrideBookTicketOutput overrideUnbook(OverrideUnbookTicketInput input)
            throws NotFoundException {
        return txManager.runInTxThrowing(() -> overrideBookTicketUC.overrideUnbook(input));
    }

    public void clean() {
        txManager.runInTx(() -> {
            cleanTicketUC.cleanTicket();
                    return null;
                }
        );
    }
}
