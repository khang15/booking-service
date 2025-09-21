package vn.jitsu.bookingservice.infrastructure.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserEntity {
    private Long id;
    private String username;
    private String passwordHash;
    private String fullName;
    private short role;     // 0=ADMIN,1=DRIVER
    private short status;   // 0=INACTIVE,1=ACTIVE
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}
