package vn.jitsu.bookingservice.infrastructure.adapter.inbound.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.facade.SessionFacade;
import vn.jitsu.bookingservice.application.port.inbound.GetSessionUC;
import vn.jitsu.bookingservice.application.port.inbound.ManageSessionUC;
import vn.jitsu.bookingservice.application.usecase.getsession.SearchSessionInput;
import vn.jitsu.bookingservice.application.usecase.managesession.CreateBookingSessionInput;
import vn.jitsu.bookingservice.application.usecase.managesession.UpdateSessionInput;
import vn.jitsu.bookingservice.common.exception.InvalidInputException;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Jsons;
import vn.jitsu.bookingservice.common.util.Page;
import vn.jitsu.bookingservice.domain.model.BookingSession;

import java.io.IOException;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static vn.jitsu.bookingservice.infrastructure.util.ServletHelper.*;

@RequiredArgsConstructor
public class SessionServlet extends HttpServlet {

    private final SessionFacade sessionFacade;

    private static final Pattern ID_PATH = Pattern.compile("^/(\\d+)$");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = Optional.ofNullable(req.getPathInfo()).orElse("");

        try {
            if (path.isEmpty() || "/".equals(path)) {
                handleListSessions(req, resp);
                return;
            }

            Matcher m = ID_PATH.matcher(path);
            if (m.matches()) {
                long id = Long.parseLong(m.group(1));
                handleGetSessionById(id, resp);
                return;
            }

            Jsons.error(resp, 404, "Not found");
        } catch (InvalidInputException e) {
            Jsons.error(resp, 400, e.getMessage());
        } catch (NotFoundException e) {
            Jsons.error(resp, 404, e.getMessage());
        } catch (Exception e) {
            Jsons.error(resp, 500, "internal_error");
        }
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            CreateBookingSessionInput input =
                    Jsons.read(req.getInputStream().readAllBytes(), CreateBookingSessionInput.class);

            sessionFacade.create(input);

            Jsons.send(resp, 201, java.util.Map.of("ok", true));
        } catch (IllegalArgumentException e) {
            Jsons.error(resp, 400, e.getMessage());
        } catch (Exception e) {
            Jsons.error(resp, 500, "internal_error");
        }
    }

    // ----------- PUT (update) ----------
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = Optional.ofNullable(req.getPathInfo()).orElse("");
        Matcher m = ID_PATH.matcher(path);

        if (!m.matches()) {
            Jsons.error(resp, 400, "Id is required in path");
            return;
        }

        try {
            Long id = Long.parseLong(m.group(1));
            UpdateSessionInput input =
                    Jsons.read(req.getInputStream().readAllBytes(), UpdateSessionInput.class);
            input.setId(id);

            sessionFacade.update(input);

            Jsons.send(resp, 200, java.util.Map.of("ok", true));
        } catch (NotFoundException e) {
            Jsons.error(resp, 404, e.getMessage());
        } catch (Exception e) {
            Jsons.error(resp, 500, "internal_error");
        }
    }

    // ----------- DELETE (delete) ----------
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
            sessionFacade.delete(id);
            resp.setStatus(200);
        } catch (NotFoundException e) {
            Jsons.error(resp, 404, e.getMessage());
        } catch (Exception e) {
            Jsons.error(resp, 500, "internal_error");
        }
    }

    private void handleListSessions(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        SearchSessionInput input = new SearchSessionInput();
        input.setRegionCode(opt(req, "regionCode", null));
        input.setStartDate(parseDate(opt(req, "startDate", null)));
        input.setEndDate(parseDate(opt(req, "endDate", null)));

        // phân trang + sort
        input.setPage(parseInt(opt(req, "page", "0"), 0));
        input.setSize(parseInt(opt(req, "size", "20"), 20));

        Page<BookingSession> page = sessionFacade.getListSession(input);
        Jsons.send(resp, 200, page);
    }

    private void handleGetSessionById(long sessionId, HttpServletResponse resp) throws Exception {
        BookingSession session = sessionFacade.getSession(sessionId);
        Jsons.send(resp, 200, session);
    }


}
