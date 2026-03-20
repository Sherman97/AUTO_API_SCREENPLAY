package com.sofka.reservas.api.tasks;

import com.sofka.reservas.api.model.ReservationWindow;
import com.sofka.reservas.api.utils.ReservationWindowFactory;
import com.sofka.reservas.api.utils.SessionKeys;
import io.restassured.http.ContentType;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Put;

import java.util.HashMap;
import java.util.Map;

public class UpdateReservationTimeSlot implements Task {

    @Override
    public <T extends Actor> void performAs(T actor) {
        String token = actor.recall(SessionKeys.TOKEN);
        Long reservationId = actor.recall(SessionKeys.RESERVATION_ID);
        ReservationWindow initialWindow = actor.recall(SessionKeys.INITIAL_WINDOW);
        ReservationWindow updatedWindow = ReservationWindowFactory.createUpdatedWindowFrom(initialWindow);

        Map<String, Object> body = new HashMap<>();
        body.put("title", "Reunion de trabajo automatizada - actualizada");
        body.put("startAt", updatedWindow.startAt());
        body.put("endAt", updatedWindow.endAt());
        body.put("attendeesCount", 6);
        body.put("notes", "Franja horaria actualizada por automatizacion");

        actor.attemptsTo(
                Put.to("/bookings/reservations/{id}")
                        .with(request -> request
                                .pathParam("id", reservationId)
                                .header("Authorization", "Bearer " + token)
                                .contentType(ContentType.JSON)
                                .body(body))
        );

        actor.remember(SessionKeys.UPDATED_WINDOW, updatedWindow);
    }

    public static UpdateReservationTimeSlot requested() {
        return Tasks.instrumented(UpdateReservationTimeSlot.class);
    }
}
