package com.sofka.reservas.api.questions;

import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;

public class LongResponseField implements Question<Long> {
    private final String jsonPath;

    public LongResponseField(String jsonPath) {
        this.jsonPath = jsonPath;
    }

    @Override
    public Long answeredBy(Actor actor) {
        return SerenityRest.lastResponse().jsonPath().getLong(jsonPath);
    }

    public static LongResponseField value(String jsonPath) {
        return new LongResponseField(jsonPath);
    }
}
