package vn.jitsu.bookingservice.infrastructure.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DriverEntity {
    private Long id;
    private Long userId;
    private String code;
    private String phone;
    private int status; // 0=INACTIVE,1=ACTIVE
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
