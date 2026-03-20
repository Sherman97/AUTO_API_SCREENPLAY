package com.sofka.reservas.api.questions;

import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;

public class BooleanResponseField implements Question<Boolean> {
    private final String jsonPath;

    public BooleanResponseField(String jsonPath) {
        this.jsonPath = jsonPath;
    }

    @Override
    public Boolean answeredBy(Actor actor) {
        return SerenityRest.lastResponse().jsonPath().getBoolean(jsonPath);
    }

    public static BooleanResponseField value(String jsonPath) {
        return new BooleanResponseField(jsonPath);
    }
}
