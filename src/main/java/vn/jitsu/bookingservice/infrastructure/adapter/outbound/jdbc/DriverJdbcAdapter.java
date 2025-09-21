package vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc;

import vn.jitsu.bookingservice.application.port.outbound.DriverRepository;
import vn.jitsu.bookingservice.domain.model.Driver;

import java.util.Optional;

public class DriverJdbcAdapter implements DriverRepository {
    @Override
    public Optional<Driver> findById(Long id) {
        return Optional.empty();
    }
}
