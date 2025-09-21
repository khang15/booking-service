package vn.jitsu.bookingservice.application.facade;

import lombok.RequiredArgsConstructor;
import vn.jitsu.bookingservice.application.port.inbound.ClaimAssignmentUC;
import vn.jitsu.bookingservice.application.port.inbound.OverrideClaimAssignmentUC;
import vn.jitsu.bookingservice.application.usecase.claimassignment.ClaimAssignmentInput;
import vn.jitsu.bookingservice.application.usecase.claimassignment.ClaimAssignmentOutput;
import vn.jitsu.bookingservice.application.usecase.overrideclaimassignment.OverrideClaimAssignmentInput;
import vn.jitsu.bookingservice.application.usecase.overrideclaimassignment.OverrideClaimAssignmentOutput;
import vn.jitsu.bookingservice.common.exception.NotFoundException;
import vn.jitsu.bookingservice.infrastructure.database.TransactionManager;

@RequiredArgsConstructor
public class AssignmentFacade {

    private final TransactionManager txManager;
    private final ClaimAssignmentUC claimAssignmentUC;
    private final OverrideClaimAssignmentUC overrideClaimAssignmentUC;

    public ClaimAssignmentOutput claim(ClaimAssignmentInput input) throws NotFoundException {
        return txManager.runInTxThrowing(() -> claimAssignmentUC.claim(input));
    }

    public ClaimAssignmentOutput unclaim(ClaimAssignmentInput input) throws NotFoundException {
        return txManager.runInTxThrowing(() -> claimAssignmentUC.unclaim(input));
    }

    public OverrideClaimAssignmentOutput overrideClaim(OverrideClaimAssignmentInput input) throws NotFoundException {
        return txManager.runInTxThrowing(() -> overrideClaimAssignmentUC.overrideClaim(input));
    }

    public OverrideClaimAssignmentOutput overrideUnClaim(OverrideClaimAssignmentInput input) throws NotFoundException {
        return txManager.runInTxThrowing(() -> overrideClaimAssignmentUC.overrideUnClaim(input));
    }

}
