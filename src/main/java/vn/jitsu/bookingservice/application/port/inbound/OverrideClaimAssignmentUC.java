package vn.jitsu.bookingservice.application.port.inbound;

import vn.jitsu.bookingservice.application.usecase.overrideclaimassignment.OverrideClaimAssignmentInput;
import vn.jitsu.bookingservice.application.usecase.overrideclaimassignment.OverrideClaimAssignmentOutput;
import vn.jitsu.bookingservice.common.exception.NotFoundException;

public interface OverrideClaimAssignmentUC {
    OverrideClaimAssignmentOutput overrideClaim(OverrideClaimAssignmentInput input) throws NotFoundException;
    OverrideClaimAssignmentOutput overrideUnClaim(OverrideClaimAssignmentInput input) throws NotFoundException;
}
