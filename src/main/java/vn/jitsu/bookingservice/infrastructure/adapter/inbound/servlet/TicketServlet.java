package vn.jitsu.bookingservice.infrastructure.adapter.inbound.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.facade.TicketFacade;
import vn.jitsu.bookingservice.application.port.inbound.BookTicketUC;
import vn.jitsu.bookingservice.application.port.inbound.GetTicketUC;
import vn.jitsu.bookingservice.application.port.inbound.ManageTicketUC;
import vn.jitsu.bookingservice.application.port.inbound.OverrideBookTicketUC;
import vn.jitsu.bookingservice.application.usecase.bookticket.BookTicketInput;
import vn.jitsu.bookingservice.application.usecase.bookticket.BookTicketOutput;
import vn.jitsu.bookingservice.application.usecase.manageticket.CreateTicketInput;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideBookTicketInput;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideBookTicketOutput;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideUnbookTicketInput;
import vn.jitsu.bookingservice.common.exception.ActionNotAllowedException;
import vn.jitsu.bookingservice.common.exception.BookingNotAllowedException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Jsons;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.Ticket;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static vn.jitsu.bookingservice.infrastructure.util.ServletHelper.parseLong;

@RequiredArgsConstructor
public class TicketServlet extends HttpServlet {

    private final TicketFacade ticketFacade;

    private static final Pattern ID_PATH = Pattern.compile("^/(\\d+)$");
    private static final Pattern ACTION_PATH = Pattern.compile("^/(\\d+)/([\\w-]+)$");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = Optional.ofNullable(req.getPathInfo()).orElse("");

        try {
            // List by session: GET /api/v1/tickets?sessionId=...
            if (path.isEmpty() || "/".equals(path)) {
                String sessionIdStr = req.getParameter("sessionId");
                if (sessionIdStr == null || sessionIdStr.isBlank()) {
                    Jsons.error(resp, 400, "sessionId is required");
                    return;
                }
                Long sessionId = parseLong(sessionIdStr, null);
                if (sessionId == null) {
                    Jsons.error(resp, 400, "sessionId must be a number");
                    return;
                }

                Page<Ticket> page = ticketFacade.getBySession(sessionId);
                Jsons.send(resp, 200, page);
                return;
            }

            // Detail: GET /api/v1/tickets/{id}
            Matcher m = ID_PATH.matcher(path);
            if (m.matches()) {
                Long id = parseLong(m.group(1), null);
                if (id == null) {
                    Jsons.error(resp, 400, "id must be a number");
                    return;
                }
                Ticket ticket = ticketFacade.getById(id);
                Jsons.send(resp, 200, ticket);
                return;
            }

            Jsons.error(resp, 404, "Not found");
        } catch (NotFoundException e) {
            Jsons.error(resp, 404, e.getMessage());
        } catch (Exception e) {
            Jsons.error(resp, 500, "internal_error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = Optional.ofNullable(req.getPathInfo()).orElse("");

        try {
            // 1) /api/v1/tickets -> create ticket
            if (path.isEmpty() || "/".equals(path)) {
                CreateTicketInput input =
                        Jsons.read(req.getInputStream().readAllBytes(), CreateTicketInput.class);

                ticketFacade.create(input);
                Jsons.send(resp, 201, Map.of("ok", true));
                return;
            }

            // 2) /api/v1/tickets/{id}/{action}
            Matcher m = ACTION_PATH.matcher(path);
            if (m.matches()) {
                Long id = Long.parseLong(m.group(1));
                String action = m.group(2).toLowerCase();

                switch (action) {
                    case "book" -> {
                        BookTicketInput input =
                                Jsons.read(req.getInputStream().readAllBytes(), BookTicketInput.class);
                        input.setTicketId(id);
                        BookTicketOutput out = ticketFacade.bookTicket(input);
                        Jsons.send(resp, 200, out);
                    }
                    case "unbook" -> {
                        BookTicketInput input =
                                Jsons.read(req.getInputStream().readAllBytes(), BookTicketInput.class);
                        input.setTicketId(id);
                        BookTicketOutput out = ticketFacade.unbookTicket(input);
                        Jsons.send(resp, 200, out);
                    }
                    case "override-book" -> {
                        OverrideBookTicketInput input =
                                Jsons.read(req.getInputStream().readAllBytes(), OverrideBookTicketInput.class);
                        input.setTicketId(id);
                        OverrideBookTicketOutput out = ticketFacade.overrideBook(input);
                        Jsons.send(resp, 200, out);
                    }
                    case "override-unbook" -> {
                        OverrideUnbookTicketInput input =
                                Jsons.read(req.getInputStream().readAllBytes(), OverrideUnbookTicketInput.class);
                        input.setTicketId(id);
                        OverrideBookTicketOutput out = ticketFacade.overrideUnbook(input);
                        Jsons.send(resp, 200, out);
                    }
                    default -> Jsons.error(resp, 404, "Unknown action: " + action);
                }
                return;
            }

            Jsons.error(resp, 404, "Not found");
        } catch (NotFoundException e) {
            Jsons.error(resp, 400, e.getMessage());
        } catch (BookingNotAllowedException e) {
            Jsons.error(resp, 409, e.getMessage());
        } catch (IllegalAccessException e) {
            Jsons.error(resp, 403, e.getMessage());
        } catch (Exception e) {
            Jsons.error(resp, 500, "internal_error");
        }
    }

    // ---------------- DELETE ----------------
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = Optional.ofNullable(req.getPathInfo()).orElse("");
        Matcher m = ID_PATH.matcher(path);
        if (!m.matches()) {
            Jsons.error(resp, 400, "Id is required in path");
            return;
        }

        try {
            Long id = Long.parseLong(m.group(1));
            ticketFacade.delete(id);
            resp.setStatus(200);
        } catch (NotFoundException e) {
            Jsons.error(resp, 404, e.getMessage());
        } catch (ActionNotAllowedException e) {
            Jsons.error(resp, 409, e.getMessage()); // conflict
        } catch (Exception e) {
            Jsons.error(resp, 500, "internal_error");
        }
    }

}
