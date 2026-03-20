package com.sofka.reservas.api.tasks;

import com.sofka.reservas.api.utils.SessionKeys;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Get;

import java.util.Objects;

public class ResolveActiveSpace implements Task {

    @Override
    public <T extends Actor> void performAs(T actor) {
        String token = actor.recall(SessionKeys.TOKEN);

        actor.attemptsTo(
                Get.resource("/locations/spaces?activeOnly=true")
                        .with(request -> request.header("Authorization", "Bearer " + token))
        );

        Long spaceId = SerenityRest.lastResponse().jsonPath().getLong("data[0].id");
        Objects.requireNonNull(spaceId, "No fue posible obtener un espacio activo para reservar");
        actor.remember(SessionKeys.SPACE_ID, spaceId);
    }

    public static ResolveActiveSpace fromCatalog() {
        return Tasks.instrumented(ResolveActiveSpace.class);
    }
}
