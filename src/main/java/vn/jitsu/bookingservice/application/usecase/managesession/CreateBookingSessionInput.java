package vn.jitsu.bookingservice.application.usecase.managesession;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
public class CreateBookingSessionInput {
    private Long id;
    private String name;
    private String regionCode;
    private LocalDate targetDate;
    private LocalDateTime startBookingTime;
    private LocalDateTime endBookingTime;
    private LocalDateTime latestCancellationTime;
    private Integer maxTicketsPerDriver;
    private Set<Long> targetDriverIds;
    private Short sessionType;
}
