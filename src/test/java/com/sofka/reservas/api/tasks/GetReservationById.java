package com.sofka.reservas.api.tasks;

import com.sofka.reservas.api.utils.SessionKeys;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Get;

public class GetReservationById implements Task {

    @Override
    public <T extends Actor> void performAs(T actor) {
        String token = actor.recall(SessionKeys.TOKEN);
        Long reservationId = actor.recall(SessionKeys.RESERVATION_ID);

        actor.attemptsTo(
                Get.resource("/bookings/reservations/{id}")
                        .with(request -> request
                                .pathParam("id", reservationId)
                                .header("Authorization", "Bearer " + token))
        );
    }

    public static GetReservationById requested() {
        return Tasks.instrumented(GetReservationById.class);
    }
}
