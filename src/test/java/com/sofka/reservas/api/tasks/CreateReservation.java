package com.sofka.reservas.api.tasks;

import com.sofka.reservas.api.model.ReservationWindow;
import com.sofka.reservas.api.utils.ReservationWindowFactory;
import com.sofka.reservas.api.utils.SessionKeys;
import io.restassured.http.ContentType;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Get;
import net.serenitybdd.screenplay.rest.interactions.Post;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CreateReservation implements Task {

    @Override
    public <T extends Actor> void performAs(T actor) {
        String token = actor.recall(SessionKeys.TOKEN);
        Long spaceId = actor.recall(SessionKeys.SPACE_ID);
        ReservationWindow initialWindow = resolveAvailableWindow(actor, token, spaceId);

        Map<String, Object> body = new HashMap<>();
        body.put("spaceId", spaceId);
        body.put("startAt", initialWindow.startAt());
        body.put("endAt", initialWindow.endAt());
        body.put("title", "Reunion de trabajo automatizada");
        body.put("attendeesCount", 6);
        body.put("notes", "Reserva creada desde pruebas Screenplay API");
        body.put("equipmentIds", List.of());

        actor.attemptsTo(
                Post.to("/bookings/reservations")
                        .with(request -> request
                                .header("Authorization", "Bearer " + token)
                                .contentType(ContentType.JSON)
                                .body(body))
        );

        int statusCode = SerenityRest.lastResponse().statusCode();
        if (statusCode != 201) {
            throw new IllegalStateException("Error creando la reserva. HTTP " + statusCode + " - " + SerenityRest.lastResponse().asString());
        }

        Long reservationId = SerenityRest.lastResponse().jsonPath().getLong("data.id");
        Objects.requireNonNull(reservationId, "No fue posible obtener el id de la reserva creada");
        actor.remember(SessionKeys.RESERVATION_ID, reservationId);
        actor.remember(SessionKeys.INITIAL_WINDOW, initialWindow);
    }

    private <T extends Actor> ReservationWindow resolveAvailableWindow(T actor, String token, Long spaceId) {
        ReservationWindow candidate = ReservationWindowFactory.createInitialWindow();

        for (int attempt = 0; attempt < 24; attempt++) {
            ReservationWindow current = shiftWindow(candidate, attempt);
            actor.attemptsTo(
                    Get.resource("/bookings/spaces/{spaceId}/availability")
                            .with(request -> request
                                    .pathParam("spaceId", spaceId)
                                    .queryParam("startAt", current.startAt())
                                    .queryParam("endAt", current.endAt())
                                    .header("Authorization", "Bearer " + token))
            );

            boolean available = SerenityRest.lastResponse().jsonPath().getBoolean("data.available");
            if (available) {
                return current;
            }
        }

        throw new IllegalStateException("No se encontró una franja disponible para crear la reserva");
    }

    private ReservationWindow shiftWindow(ReservationWindow baseWindow, int hourOffset) {
        if (hourOffset == 0) {
            return baseWindow;
        }
        java.time.Instant shiftedStart = java.time.Instant.parse(baseWindow.startAt()).plus(hourOffset, java.time.temporal.ChronoUnit.HOURS);
        java.time.Instant shiftedEnd = java.time.Instant.parse(baseWindow.endAt()).plus(hourOffset, java.time.temporal.ChronoUnit.HOURS);
        return new ReservationWindow(shiftedStart.toString(), shiftedEnd.toString());
    }

    public static CreateReservation forLocation() {
        return Tasks.instrumented(CreateReservation.class);
    }
}
