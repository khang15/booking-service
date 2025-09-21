package vn.jitsu.bookingservice.application.usecase.bookticket;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookTicketInput {
    private Long ticketId;
    private Long driverId;
}
