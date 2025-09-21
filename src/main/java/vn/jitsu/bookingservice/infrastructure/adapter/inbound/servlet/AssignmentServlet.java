package vn.jitsu.bookingservice.infrastructure.adapter.inbound.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.facade.AssignmentFacade;
import vn.jitsu.bookingservice.application.usecase.claimassignment.ClaimAssignmentInput;
import vn.jitsu.bookingservice.application.usecase.claimassignment.ClaimAssignmentOutput;
import vn.jitsu.bookingservice.application.usecase.overrideclaimassignment.OverrideClaimAssignmentInput;
import vn.jitsu.bookingservice.application.usecase.overrideclaimassignment.OverrideClaimAssignmentOutput;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.common.util.Jsons;

import java.io.IOException;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class AssignmentServlet extends HttpServlet {

    private final AssignmentFacade assignmentFacade;

    private static final Pattern ACTION_PATH = Pattern.compile("^/(\\d+)/([\\w-]+)$");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = Optional.ofNullable(req.getPathInfo()).orElse("");

        try {
            Matcher m = ACTION_PATH.matcher(path);
            if (!m.matches()) {
                Jsons.error(resp, 404, "Not found");
                return;
            }

            Long assignmentId = Long.parseLong(m.group(1));
            String action = m.group(2).toLowerCase();

            switch (action) {
                case "claim" -> {
                    ClaimAssignmentInput input =
                            Jsons.read(req.getInputStream().readAllBytes(), ClaimAssignmentInput.class);
                    input.setAssignmentId(assignmentId);
                    ClaimAssignmentOutput out = assignmentFacade.claim(input);
                    Jsons.send(resp, 200, out);
                }
                case "unclaim" -> {
                    ClaimAssignmentInput input =
                            Jsons.read(req.getInputStream().readAllBytes(), ClaimAssignmentInput.class);
                    input.setAssignmentId(assignmentId);
                    ClaimAssignmentOutput out = assignmentFacade.unclaim(input);
                    Jsons.send(resp, 200, out);
                }
                case "override-claim" -> {
                    OverrideClaimAssignmentInput input =
                            Jsons.read(req.getInputStream().readAllBytes(), OverrideClaimAssignmentInput.class);
                    input.setAssignmentId(assignmentId);
                    OverrideClaimAssignmentOutput out = assignmentFacade.overrideClaim(input);
                    Jsons.send(resp, 200, out);
                }
                case "override-unclaim" -> {
                    OverrideClaimAssignmentInput input =
                            Jsons.read(req.getInputStream().readAllBytes(), OverrideClaimAssignmentInput.class);
                    input.setAssignmentId(assignmentId);
                    OverrideClaimAssignmentOutput out = assignmentFacade.overrideUnClaim(input);
                    Jsons.send(resp, 200, out);
                }
                default -> Jsons.error(resp, 404, "Unknown action: " + action);
            }

        } catch (NotFoundException e) {
            Jsons.error(resp, 404, e.getMessage());
        } catch (IllegalArgumentException e) {
            Jsons.error(resp, 400, e.getMessage());
        } catch (Exception e) {
            Jsons.error(resp, 500, "internal_error");
        }
    }
}
