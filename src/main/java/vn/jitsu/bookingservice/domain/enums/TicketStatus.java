package vn.jitsu.bookingservice.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TicketStatus {
    AVAILABLE((short) 0),
    BOOKED((short) 1),
    CLAIMING((short) 2),
    EXPIRED((short) 3);

    private final short value;

    public static TicketStatus fromValue(short value) {
        for (TicketStatus ticketStatus : TicketStatus.values()) {
            if (ticketStatus.value == value) {
                return ticketStatus;
            }
        }

        return null;
    }
}

