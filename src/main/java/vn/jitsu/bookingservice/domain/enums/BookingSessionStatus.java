package vn.jitsu.bookingservice.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BookingSessionStatus {
    OPEN((short) 1),
    EXPIRED((short) 2);

    private final short value;
}
