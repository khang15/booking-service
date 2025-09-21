package vn.jitsu.bookingservice.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AssignmentStatus {
    UNCLAIMED((short) 0),
    CLAIMED((short) 1);

    private final short value;

    public static AssignmentStatus fromValue(short value) {

        for (AssignmentStatus status : AssignmentStatus.values()) {
            if (status.value == value) {
                return status;
            }
        }

        return null;
    }
}
