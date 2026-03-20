package com.sofka.reservas.api.runners;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
        features = "src/test/resources/features/gestion_reservas_locacion.feature",
        glue = "com.sofka.reservas.api.stepdefinitions",
        snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class BookingReservationRunner {
}
