package com.oceanview.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ReservationNumberGenerator - Generates unique reservation numbers.
 * Format: OVR-YYYYMM-XXXX (e.g., OVR-202506-0001)
 */
public class ReservationNumberGenerator {

    private static final AtomicInteger counter = new AtomicInteger(0);

    public static String generate() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        int seq = counter.incrementAndGet();
        return String.format("OVR-%s-%04d", datePart, seq);
    }

    public static String generateFromDB(int lastId) {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        return String.format("OVR-%s-%04d", datePart, lastId + 1);
    }
}
