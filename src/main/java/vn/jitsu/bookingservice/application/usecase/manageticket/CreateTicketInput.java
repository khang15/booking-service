package vn.jitsu.bookingservice.application.usecase.manageticket;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CreateTicketInput {
    private Long sessionId;
    private String zone;
    private LocalDate targetDate;
}
