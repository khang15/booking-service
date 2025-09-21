package vn.jitsu.bookingservice.infrastructure.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketEntity {
    private Long id;
    private Long sessionId;
    private String zone;
    private java.time.LocalDate targetDate;
    private short status; // 0=AVAILABLE,1=LOCKED,2=BOOKED,3=CANCELLED
    private Long bookedByDriverId;
    private java.time.LocalDateTime bookedAt;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}
