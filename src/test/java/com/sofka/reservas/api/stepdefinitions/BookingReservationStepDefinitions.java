package com.sofka.reservas.api.stepdefinitions;

import com.sofka.reservas.api.model.ReservationWindow;
import com.sofka.reservas.api.questions.BooleanResponseField;
import com.sofka.reservas.api.questions.LongResponseField;
import com.sofka.reservas.api.questions.ResponseStatusCode;
import com.sofka.reservas.api.questions.StringResponseField;
import com.sofka.reservas.api.tasks.AuthenticateCollaborator;
import com.sofka.reservas.api.tasks.CreateReservation;
import com.sofka.reservas.api.tasks.GetReservationById;
import com.sofka.reservas.api.tasks.ResolveActiveSpace;
import com.sofka.reservas.api.tasks.UpdateReservationTimeSlot;
import com.sofka.reservas.api.utils.SessionKeys;
import com.sofka.reservas.api.utils.TestEnvironment;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class BookingReservationStepDefinitions {
    private Actor collaborator;

    @Before
    public void configureScenario() {
        OnStage.setTheStage(new OnlineCast());
        collaborator = OnStage.theActorCalled("Usuario colaborador");
        collaborator.can(CallAnApi.at(TestEnvironment.API_BASE_URL));
    }

    @Dado("que el usuario colaborador se encuentra autenticado en la plataforma")
    public void queElUsuarioColaboradorSeEncuentraAutenticadoEnLaPlataforma() {
        if (collaborator.recall(SessionKeys.TOKEN) == null) {
            collaborator.attemptsTo(AuthenticateCollaborator.inPlatform());
        }
    }

    @Dado("que existe una reserva de locacion registrada")
    public void queExisteUnaReservaDeLocacionRegistrada() {
        ensureAuthenticatedReservationExists();
    }

    @Dado("que existe una reserva de locacion actualizada")
    public void queExisteUnaReservaDeLocacionActualizada() {
        ensureAuthenticatedReservationExists();
        collaborator.attemptsTo(UpdateReservationTimeSlot.requested());
    }

    @Cuando("registra una reserva de locacion indicando la fecha y la franja horaria requeridas")
    public void registraUnaReservaDeLocacionIndicandoLaFechaYLaFranjaHorariaRequeridas() {
        collaborator.attemptsTo(ResolveActiveSpace.fromCatalog(), CreateReservation.forLocation());
    }

    @Cuando("consulta la reserva")
    public void consultaLaReserva() {
        collaborator.attemptsTo(GetReservationById.requested());
    }

    @Cuando("actualiza la franja horaria de la reserva")
    public void actualizaLaFranjaHorariaDeLaReserva() {
        collaborator.attemptsTo(UpdateReservationTimeSlot.requested());
    }

    @Entonces("el sistema registra exitosamente la reserva")
    public void elSistemaRegistraExitosamenteLaReserva() {
        collaborator.should(
                seeThat(ResponseStatusCode.value(), equalTo(201)),
                seeThat(BooleanResponseField.value("ok"), equalTo(true)),
                seeThat(LongResponseField.value("data.id"), notNullValue())
        );
    }

    @Entonces("el sistema muestra la informacion correspondiente de la reserva")
    public void elSistemaMuestraLaInformacionCorrespondienteDeLaReserva() {
        ReservationWindow initialWindow = collaborator.recall(SessionKeys.INITIAL_WINDOW);
        Long reservationId = collaborator.recall(SessionKeys.RESERVATION_ID);

        collaborator.should(
                seeThat(ResponseStatusCode.value(), equalTo(200)),
                seeThat(BooleanResponseField.value("ok"), equalTo(true)),
                seeThat(LongResponseField.value("data.id"), equalTo(reservationId)),
                seeThat(StringResponseField.value("data.startAt"), equalTo(initialWindow.startAt())),
                seeThat(StringResponseField.value("data.endAt"), equalTo(initialWindow.endAt()))
        );
    }

    @Entonces("el sistema guarda exitosamente los cambios de la reserva")
    public void elSistemaGuardaExitosamenteLosCambiosDeLaReserva() {
        ReservationWindow updatedWindow = collaborator.recall(SessionKeys.UPDATED_WINDOW);

        collaborator.should(
                seeThat(ResponseStatusCode.value(), equalTo(200)),
                seeThat(BooleanResponseField.value("ok"), equalTo(true)),
                seeThat(StringResponseField.value("data.startAt"), equalTo(updatedWindow.startAt())),
                seeThat(StringResponseField.value("data.endAt"), equalTo(updatedWindow.endAt()))
        );
    }

    @Entonces("el sistema muestra la informacion actualizada de la reserva")
    public void elSistemaMuestraLaInformacionActualizadaDeLaReserva() {
        ReservationWindow updatedWindow = collaborator.recall(SessionKeys.UPDATED_WINDOW);

        collaborator.should(
                seeThat(ResponseStatusCode.value(), equalTo(200)),
                seeThat(BooleanResponseField.value("ok"), equalTo(true)),
                seeThat(StringResponseField.value("data.startAt"), equalTo(updatedWindow.startAt())),
                seeThat(StringResponseField.value("data.endAt"), equalTo(updatedWindow.endAt()))
        );
    }

    private void ensureAuthenticatedReservationExists() {
        if (collaborator.recall(SessionKeys.TOKEN) == null) {
            collaborator.attemptsTo(AuthenticateCollaborator.inPlatform());
        }
        if (collaborator.recall(SessionKeys.SPACE_ID) == null) {
            collaborator.attemptsTo(ResolveActiveSpace.fromCatalog());
        }
        if (collaborator.recall(SessionKeys.RESERVATION_ID) == null) {
            collaborator.attemptsTo(CreateReservation.forLocation());
        }
    }
}
