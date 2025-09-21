package vn.jitsu.bookingservice.domain.model;

import vn.jitsu.bookingservice.domain.enums.TicketStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Ticket {
    private Long id;
    private Long sessionId;
    private String zone;
    private TicketStatus status;
    private LocalDate targetDate;
    private Long bookedByDriverId;
    private LocalDateTime bookedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public String getZone() {
        return zone;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public Long getBookedByDriverId() {
        return bookedByDriverId;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public Ticket(Long sessionId, String zone, LocalDate targetDate) {
        this.sessionId = sessionId;
        this.zone = zone;
        this.targetDate = targetDate;
        this.status = TicketStatus.AVAILABLE;
    }

    public Ticket(Long id, Long sessionId, String zone, TicketStatus status, LocalDate targetDate, Long bookedByDriverId, LocalDateTime bookedAt) {
        this.sessionId = sessionId;
        this.zone = zone;
        this.status = status;
        this.targetDate = targetDate;
        this.bookedByDriverId = bookedByDriverId;
        this.bookedAt = bookedAt;
        this.id = id;
    }

    public void bookedBy(Long driverId) {
        this.bookedByDriverId = driverId;
        this.status = TicketStatus.BOOKED;
        this.bookedAt = LocalDateTime.now();
    }

    public void unbooked() {
        this.bookedByDriverId = null;
        this.status = TicketStatus.AVAILABLE;
    }

    public void overrideBook(Long driverId) {
        this.bookedByDriverId = driverId;
        this.status = TicketStatus.BOOKED;
        this.bookedAt = LocalDateTime.now();
    }

    public void overrideUnbook() {
        this.bookedByDriverId = null;
        this.status = TicketStatus.AVAILABLE;
    }

    public void claim() {
        this.status = TicketStatus.CLAIMING;
    }

    public void unclaim() {
        this.status = TicketStatus.BOOKED;
    }

    public boolean availableTicket() {
        return status == TicketStatus.AVAILABLE;
    }

    public boolean ownTicket(Long driverId) {
        return bookedByDriverId != null && bookedByDriverId.equals(driverId);
    }

    public String buildLockKey() {
        return "book:ticket:" + id;
    }
}
