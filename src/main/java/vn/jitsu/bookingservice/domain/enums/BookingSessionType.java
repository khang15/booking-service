package vn.jitsu.bookingservice.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BookingSessionType {
    OPEN((short) 0),
    LIMIT((short) 1);

    private final short value;

    public static BookingSessionType fromValue(short value) {
        for (BookingSessionType bookingSessionType : BookingSessionType.values()) {
            if (bookingSessionType.getValue() == value) {
                return bookingSessionType;
            }
        }

        return null;
    }
}
