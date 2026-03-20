package com.sofka.reservas.api.questions;

import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;

public class StringResponseField implements Question<String> {
    private final String jsonPath;

    public StringResponseField(String jsonPath) {
        this.jsonPath = jsonPath;
    }

    @Override
    public String answeredBy(Actor actor) {
        return SerenityRest.lastResponse().jsonPath().getString(jsonPath);
    }

    public static StringResponseField value(String jsonPath) {
        return new StringResponseField(jsonPath);
    }
}
