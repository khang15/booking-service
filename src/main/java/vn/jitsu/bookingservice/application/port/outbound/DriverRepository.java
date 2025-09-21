package vn.jitsu.bookingservice.application.port.outbound;

import vn.jitsu.bookingservice.domain.model.Driver;

import java.util.Optional;

public interface DriverRepository {
    Optional<Driver> findById(Long id);
}
