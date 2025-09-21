package vn.jitsu.bookingservice.common.util;

import java.util.List;
import java.util.Optional;

public record Page<T>(
    List<T> content,
    int page,
    int size,
    Integer nextPage
) {}
