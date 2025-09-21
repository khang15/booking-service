package vn.jitsu.bookingservice.application.port.inbound;

import vn.jitsu.bookingservice.application.usecase.claimassignment.ClaimAssignmentInput;
import vn.jitsu.bookingservice.application.usecase.claimassignment.ClaimAssignmentOutput;
import vn.jitsu.bookingservice.common.exception.NotFoundException;

public interface ClaimAssignmentUC {
    ClaimAssignmentOutput claim(ClaimAssignmentInput input) throws NotFoundException;
    ClaimAssignmentOutput unclaim(ClaimAssignmentInput input) throws NotFoundException;
}
