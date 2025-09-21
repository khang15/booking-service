package vn.jitsu.bookingservice.domain.model;

import vn.jitsu.bookingservice.domain.enums.AssignmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Assignment {
    private Long id;
    private String zone;
    private LocalDate targetDate;
    private Long ticketId;
    private AssignmentStatus status;
    private LocalDateTime claimAt;
    private LocalDateTime creatAt;

    public Assignment(Long id, String zone, LocalDate targetDate, Long ticketId, AssignmentStatus status) {
        this.id = id;
        this.zone = zone;
        this.targetDate = targetDate;
        this.ticketId = ticketId;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getZone() {
        return zone;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void useTicketToClaim(Long ticketId) {
        this.ticketId = ticketId;
        this.status = AssignmentStatus.CLAIMED;
        this.claimAt = LocalDateTime.now();
    }

    public void unclaim(Long ticketId) {
        if (!this.ticketId.equals(ticketId)) {
            throw new IllegalArgumentException("Ticket id mismatch");
        }

        this.ticketId = null;
        this.status = AssignmentStatus.UNCLAIMED;
    }

    public void removeTicket() {
        this.ticketId = null;
        this.status = AssignmentStatus.UNCLAIMED;
    }

    public void overrideClaim(Long ticketId) {
        this.ticketId = ticketId;
        this.status = AssignmentStatus.CLAIMED;
        this.claimAt = LocalDateTime.now();
    }

    public String buildLockKey() {
        return "claim:assignment:" + id;
    }

    public boolean claimed() {
        return status == AssignmentStatus.CLAIMED;
    }
}
