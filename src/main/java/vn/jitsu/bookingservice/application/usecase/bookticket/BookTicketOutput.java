package vn.jitsu.bookingservice.application.usecase.bookticket;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookTicketOutput {
    private boolean status;
    private String msg;
}
