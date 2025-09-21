package vn.jitsu.bookingservice.application.usecase.overrideclaimassignment;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OverrideClaimAssignmentInput {
    private Long assignmentId;
    private Long targetDriverId;
}
