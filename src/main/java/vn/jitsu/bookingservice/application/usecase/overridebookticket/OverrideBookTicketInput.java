package vn.jitsu.bookingservice.application.usecase.overridebookticket;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OverrideBookTicketInput {
    private Long targetDriverId;
    private Long ticketId;
}
