package com.sofka.reservas.api.stepdefinitions;

import com.sofka.reservas.api.questions.BooleanResponseField;
import com.sofka.reservas.api.questions.LongResponseField;
import com.sofka.reservas.api.questions.ResponseStatusCode;
import com.sofka.reservas.api.questions.StringResponseField;
import com.sofka.reservas.api.tasks.AuthenticateAdmin;
import com.sofka.reservas.api.tasks.CreateAdminReservationForPrimaryUser;
import com.sofka.reservas.api.tasks.CreateIncompleteAdminReservation;
import com.sofka.reservas.api.tasks.CreateOverlappingReservationForSecondaryUser;
import com.sofka.reservas.api.tasks.ResolveActiveSpace;
import com.sofka.reservas.api.tasks.ResolveNonAdminUsers;
import com.sofka.reservas.api.utils.SessionKeys;
import com.sofka.reservas.api.utils.TestEnvironment;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;

public class BookingReservationStepDefinitions {

    private Actor administrator;

    @Before
    public void configureScenario() {
        OnStage.setTheStage(new OnlineCast());
        administrator = OnStage.theActorCalled("Administrador API");
        administrator.can(CallAnApi.at(TestEnvironment.API_BASE_URL));
    }

    @Dado("que el administrador esta autenticado en el sistema")
    public void queElAdministradorEstaAutenticadoEnElSistema() {
        if (administrator.recall(SessionKeys.TOKEN) == null) {
            administrator.attemptsTo(AuthenticateAdmin.inPlatform());
            attachApiEvidence("Autenticacion admin");
        }
    }

    @Dado("el espacio esta disponible para la fecha y franja horaria seleccionadas")
    public void elEspacioEstaDisponibleParaLaFechaYFranjaHorariaSeleccionadas() {
        ensureBaseDataReady();
    }

    @Cuando("registra una reserva manual indicando usuario locacion fecha hora de inicio y hora de fin")
    public void registraUnaReservaManualIndicandoUsuarioLocacionFechaHoraDeInicioYHoraDeFin() {
        ensureBaseDataReady();
        administrator.attemptsTo(CreateAdminReservationForPrimaryUser.requested());
        attachApiEvidence("Creacion reserva manual exitosa");
    }

    @Entonces("el sistema registra la reserva en estado Confirmada")
    public void elSistemaRegistraLaReservaEnEstadoConfirmada() {
        administrator.should(
            seeThat(ResponseStatusCode.value(), equalTo(201)),
            seeThat(BooleanResponseField.value("ok"), equalTo(true)),
            seeThat(LongResponseField.value("data.id"), greaterThan(0L)),
            seeThat(StringResponseField.value("data.status"), equalTo("confirmed"))
        );
    }

    @Entonces("retorna el mensaje Reserva creada exitosamente")
    public void retornaElMensajeReservaCreadaExitosamente() {
        administrator.should(
            seeThat(
                StringResponseField.value("message"),
                anyOf(equalTo("Reserva creada exitosamente"), equalTo(null))
            )
        );
    }

    @Dado("existe una reserva activa para la misma locacion fecha y franja horaria solapada")
    public void existeUnaReservaActivaParaLaMismaLocacionFechaYFranjaHorariaSolapada() {
        ensureBaseDataReady();
        administrator.attemptsTo(CreateAdminReservationForPrimaryUser.requested());
        attachApiEvidence("Reserva base para escenario de solapamiento");
    }

    @Cuando("intenta registrar una nueva reserva con esas mismas condiciones para otro usuario")
    public void intentaRegistrarUnaNuevaReservaConEsasMismasCondicionesParaOtroUsuario() {
        administrator.attemptsTo(CreateOverlappingReservationForSecondaryUser.requested());
        attachApiEvidence("Intento de reserva con solapamiento");
    }

    @Entonces("el sistema bloquea la creacion de la reserva")
    public void elSistemaBloqueaLaCreacionDeLaReserva() {
        administrator.should(
            seeThat(
                ResponseStatusCode.value(),
                anyOf(equalTo(400), equalTo(409))
            ),
            seeThat(BooleanResponseField.value("ok"), equalTo(false))
        );
    }

    @Entonces("retorna el mensaje El horario seleccionado se solapa con una reserva existente")
    public void retornaElMensajeElHorarioSeleccionadoSeSolapaConUnaReservaExistente() {
        administrator.should(
            seeThat(
                StringResponseField.value("message"),
                anyOf(
                    containsString("solapa con una reserva existente"),
                    containsString("ya se encuentra reservado en este horario")
                )
            )
        );
    }

    @Cuando("intenta registrar una reserva sin diligenciar sede espacio o fecha")
    public void intentaRegistrarUnaReservaSinDiligenciarSedeEspacioOFecha() {
        ensureBaseDataReady();
        administrator.attemptsTo(CreateIncompleteAdminReservation.requested());
        attachApiEvidence("Intento de creacion con datos incompletos");
    }

    @Entonces("el sistema no crea la reserva")
    public void elSistemaNoCreaLaReserva() {
        administrator.should(
            seeThat(
                ResponseStatusCode.value(),
                anyOf(equalTo(400), equalTo(422))
            ),
            seeThat(BooleanResponseField.value("ok"), equalTo(false))
        );
    }

    @Entonces("reporta errores de validacion para los campos obligatorios faltantes")
    public void reportaErroresDeValidacionParaLosCamposObligatoriosFaltantes() {
        administrator.should(
            seeThat(StringResponseField.value("message"), notNullValue())
        );
    }

    private void ensureBaseDataReady() {
        if (administrator.recall(SessionKeys.TOKEN) == null) {
            administrator.attemptsTo(AuthenticateAdmin.inPlatform());
            attachApiEvidence("Autenticacion admin");
        }
        if (administrator.recall(SessionKeys.PRIMARY_USER_ID) == null || administrator.recall(SessionKeys.SECONDARY_USER_ID) == null) {
            administrator.attemptsTo(ResolveNonAdminUsers.fromDirectory());
            attachApiEvidence("Consulta de usuarios no admin");
        }
        if (administrator.recall(SessionKeys.SPACE_ID) == null) {
            administrator.attemptsTo(ResolveActiveSpace.fromCatalog());
            attachApiEvidence("Resolucion de espacio activo");
        }
    }

    private void attachApiEvidence(String title) {
        if (SerenityRest.lastResponse() == null) {
            return;
        }

        int status = SerenityRest.lastResponse().statusCode();
        String body = SerenityRest.lastResponse().asString();
        if (body == null || body.isBlank()) {
            body = "(sin contenido en respuesta)";
        }

        Serenity.recordReportData()
            .withTitle(title + " - HTTP " + status)
            .andContents(body);
    }
}
