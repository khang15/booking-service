package vn.jitsu.bookingservice.domain.model;

import vn.jitsu.bookingservice.domain.enums.BookingSessionType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class BookingSession {
    private Long id;
    private String regionCode;
    private String name;
    private LocalDate targetDate;
    private BookingSessionType sessionType;
    private Set<Long> targetDriverIds = new HashSet<>();
    private LocalDateTime startBookingTime;
    private LocalDateTime endBookingTime;
    private LocalDateTime latestCancellationTime;
    private int maxTicketsPerDriver;

    public BookingSession(String regionCode, String name, LocalDate targetDate, Set<Long> targetDriverIds, LocalDateTime startBookingTime, LocalDateTime endBookingTime, LocalDateTime latestCancellationTime, int maxTicketsPerDriver, BookingSessionType sessionType) {

        if (endBookingTime.isBefore(startBookingTime)) {
            throw new IllegalArgumentException("endBookingTime must be before startBookingTime");
        }

        if (maxTicketsPerDriver <= 0) {
            throw new IllegalArgumentException("maxTicketsPerDriver must be greater than 0");
        }

        this.regionCode = regionCode;
        this.name = name;
        this.targetDate = targetDate;
        this.targetDriverIds = targetDriverIds;
        this.startBookingTime = startBookingTime;
        this.endBookingTime = endBookingTime;
        this.latestCancellationTime = latestCancellationTime;
        this.maxTicketsPerDriver = maxTicketsPerDriver;
        this.sessionType = sessionType;
    }


    public BookingSession(Long id, String regionCode, String name, LocalDate targetDate, Set<Long> targetDriverIds, LocalDateTime startBookingTime, LocalDateTime endBookingTime, LocalDateTime latestCancellationTime, int maxTicketsPerDriver, BookingSessionType sessionType) {
        this.id = id;
        this.regionCode = regionCode;
        this.name = name;
        this.targetDate = targetDate;
        this.targetDriverIds = targetDriverIds;
        this.startBookingTime = startBookingTime;
        this.endBookingTime = endBookingTime;
        this.latestCancellationTime = latestCancellationTime;
        this.maxTicketsPerDriver = maxTicketsPerDriver;
        this.sessionType = sessionType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public String getName() {
        return name;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public Set<Long> getTargetDriverIds() {
        return targetDriverIds;
    }

    public LocalDateTime getStartBookingTime() {
        return startBookingTime;
    }

    public LocalDateTime getEndBookingTime() {
        return endBookingTime;
    }

    public LocalDateTime getLatestCancellationTime() {
        return latestCancellationTime;
    }

    public int getMaxTicketsPerDriver() {
        return maxTicketsPerDriver;
    }

    public BookingSessionType getSessionType() {
        return sessionType;
    }

    public boolean inBookingTime() {
        LocalDateTime now = LocalDateTime.now();
        return startBookingTime.isBefore(now) && endBookingTime.isAfter(now);
    }

    public boolean isPermitDriver(Long driverId) {
        return targetDriverIds.isEmpty() || targetDriverIds.contains(driverId);
    }

    public boolean inCancellationTime() {
        return latestCancellationTime.isAfter(LocalDateTime.now());
    }

    public boolean isLimit() {
        return sessionType.equals(BookingSessionType.LIMIT);
    }
}
