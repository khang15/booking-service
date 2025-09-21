package vn.jitsu.bookingservice.infrastructure.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AssignmentEntity {
    private Long id;
    private Long ticketId;
    private LocalDate targetDate;
    private short status; // 0=UNCLAIMED,1=CLAIMED
    private String zone;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}
