package com.sofka.reservas.api.utils;

import com.sofka.reservas.api.model.ReservationWindow;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class ReservationWindowFactory {
    private static final AtomicInteger WINDOW_SEQUENCE = new AtomicInteger(0);

    private ReservationWindowFactory() {
    }

    public static ReservationWindow createInitialWindow() {
        int sequence = WINDOW_SEQUENCE.getAndIncrement();
        Instant startAt = Instant.now()
                .plus(2, ChronoUnit.DAYS)
                .plus(sequence * 2L, ChronoUnit.HOURS)
                .truncatedTo(ChronoUnit.MINUTES);
        Instant endAt = startAt.plus(45, ChronoUnit.MINUTES);
        return new ReservationWindow(startAt.toString(), endAt.toString());
    }

    public static ReservationWindow createUpdatedWindowFrom(ReservationWindow baseWindow) {
        Instant currentStart = Instant.parse(baseWindow.startAt());
        Instant updatedStart = currentStart.plus(2, ChronoUnit.HOURS);
        Instant updatedEnd = updatedStart.plus(45, ChronoUnit.MINUTES);
        return new ReservationWindow(updatedStart.toString(), updatedEnd.toString());
    }
}
