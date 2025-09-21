package vn.jitsu.bookingservice.application.usecase.claimassignment;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClaimAssignmentInput {
    private Long driverId;
    private Long assignmentId;
}
