package vn.jitsu.bookingservice.infrastructure.entity;

import lombok.Getter;
import lombok.Setter;


import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class BookingSessionEntity {
    private Long id;
    private String name;
    private String regionCode;
    private LocalDate targetDate;
    private LocalDateTime startBookingTime;
    private LocalDateTime endBookingTime;
    private LocalDateTime latestCancellationTime;
    private int maxTicketsPerDriver;
    private short sessionType;
    private short status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
