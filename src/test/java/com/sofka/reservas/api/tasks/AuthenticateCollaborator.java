package com.sofka.reservas.api.tasks;

import com.sofka.reservas.api.utils.SessionKeys;
import com.sofka.reservas.api.utils.TestEnvironment;
import io.restassured.http.ContentType;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AuthenticateCollaborator implements Task {

    @Override
    public <T extends Actor> void performAs(T actor) {
        String uniqueIdentifier = String.valueOf(System.currentTimeMillis());
        String collaboratorEmail = "colaborador." + uniqueIdentifier + "@sofka.com.co";
        String collaboratorName = "Colaborador " + uniqueIdentifier;

        Map<String, Object> body = new HashMap<>();
        body.put("name", collaboratorName);
        body.put("email", collaboratorEmail);
        body.put("password", TestEnvironment.USER_PASSWORD);

        actor.attemptsTo(
                Post.to("/auth/register")
                        .with(request -> request.contentType(ContentType.JSON).body(body))
        );

        String token = SerenityRest.lastResponse().jsonPath().getString("data.token");
        Objects.requireNonNull(token, "No fue posible recuperar el token del usuario autenticado");
        actor.remember(SessionKeys.TOKEN, token);
    }

    public static AuthenticateCollaborator inPlatform() {
        return Tasks.instrumented(AuthenticateCollaborator.class);
    }
}
