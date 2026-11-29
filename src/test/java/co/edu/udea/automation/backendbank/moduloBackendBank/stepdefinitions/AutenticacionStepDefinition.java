package co.edu.udea.automation.backendbank.moduloBackendBank.stepdefinitions;

import co.edu.udea.automation.backendbank.moduloBackendBank.models.Cliente;
import co.edu.udea.automation.backendbank.moduloBackendBank.questions.RespuestaDelServicio;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.CambiarEstadoDelCliente;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.ConsultarSaldo;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.IngresarAlBanco;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.RegistrarCliente;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

import java.util.UUID;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;

// HU 1.4: Sign in to the system
public class AutenticacionStepDefinition {

    private static final int INTENTOS_MAXIMOS = 3;

    private Cliente cliente;

    @Given("I am registered at the bank")
    public void queEstoyRegistradoEnElBanco() {
        cliente = Cliente.aleatorio();
        OnStage.theActorCalled("Cliente").attemptsTo(RegistrarCliente.conLosDatos(cliente));
    }

    @And("my status is active")
    public void miEstadoEsActivo() {
        // The registration response is the last one the actor received: it confirms the starting status.
        OnStage.theActorInTheSpotlight().should(seeThat(RespuestaDelServicio.elEstado(), equalTo("activo")));
    }

    @And("my status is inactive")
    public void myStatusIsInactive() {
        String idCliente = OnStage.theActorInTheSpotlight().recall("idCliente");
        String adminUsuario = credencial("ADMIN_USUARIO");
        String adminContrasena = credencial("ADMIN_CONTRASENA");

        Actor admin = OnStage.theActorCalled("administrator");
        admin.attemptsTo(IngresarAlBanco.conUsuarioYContrasena(adminUsuario, adminContrasena));
        admin.should(seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)));

        String token = admin.asksFor(RespuestaDelServicio.elToken());
        admin.attemptsTo(CambiarEstadoDelCliente.a(
                idCliente, "inactivo", "prueba E2E de ingreso con usuario inactivo", token));
        admin.should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)),
                seeThat(RespuestaDelServicio.elEstado(), equalTo("inactivo")),
                seeThat(RespuestaDelServicio.elMensaje(), equalTo("el cambio se realizó exitosamente")));

        OnStage.theActorCalled("Cliente");
    }

    @And("my status is blocked")
    public void myStatusIsBlocked() {
        // Escenario @manual: el bloqueo permanente no se puede provocar por la API.
    }

    @When("I enter my correct username and password")
    public void ingresoMiUsuarioYContrasenaCorrectos() {
        OnStage.theActorInTheSpotlight().attemptsTo(
                IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), cliente.contrasena()));
    }

    @When("I enter my correct username together with an incorrect password")
    public void ingresoMiUsuarioCorrectoJuntoConUnaContrasenaIncorrecta() {
        OnStage.theActorInTheSpotlight().attemptsTo(
                IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), "ContrasenaIncorrecta99"));
    }

    @Then("I sign in to the bank")
    public void ingresoAlBanco() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)),
                seeThat(RespuestaDelServicio.elToken(), not(isEmptyOrNullString())));
    }

    @And("I can use the services that correspond to me")
    public void puedoUsarLosServiciosQueMeCorresponden() {
        String token = OnStage.theActorInTheSpotlight().asksFor(RespuestaDelServicio.elToken());
        OnStage.theActorInTheSpotlight().attemptsTo(
                ConsultarSaldo.deLaCuenta(UUID.randomUUID().toString()).conElToken(token));
        OnStage.theActorInTheSpotlight().should(seeThat(RespuestaDelServicio.elCodigo(), not(equalTo(401))));
    }

    @Then("access is denied")
    public void seRechazaElAcceso() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elCodigo(), allOf(greaterThanOrEqualTo(400), lessThan(500))),
                seeThat(RespuestaDelServicio.elToken(), isEmptyOrNullString()));
    }

    @And("I am told that the username or the password is invalid")
    public void seMeInformaQueElUsuarioOLaContrasenaSonInvalidos() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elMensaje(), equalTo("el usuario o la contraseña son inválidos")));
    }

    @And("I am told that my user is inactive and I must contact the bank")
    public void iAmToldThatMyUserIsInactiveAndIMustContactTheBank() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(403)),
                seeThat(RespuestaDelServicio.elMensaje(), equalTo("su usuario está inactivo y debe contactar al banco")));
    }

    @And("I am told that my user is blocked and I must contact the bank")
    public void iAmToldThatMyUserIsBlockedAndIMustContactTheBank() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elMensaje(), equalTo("su usuario está bloqueado y debe contactar al banco")));
    }

    @And("I have entered an incorrect username or password consecutively, exceeding the maximum number of allowed attempts")
    public void heIngresadoUsuarioOContrasenaIncorrectosDeFormaConsecutiva() {
        for (int intento = 1; intento <= INTENTOS_MAXIMOS; intento++) {
            OnStage.theActorInTheSpotlight().attemptsTo(
                    IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), "ContrasenaIncorrecta99"));
        }
    }

    @When("I try to sign in again")
    public void intentoIngresarNuevamente() {
        OnStage.theActorInTheSpotlight().attemptsTo(
                IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), cliente.contrasena()));
    }

    @Then("my user is temporarily locked")
    public void miUsuarioQuedaBloqueadoTemporalmente() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(423)),
                seeThat(RespuestaDelServicio.elMensaje(), containsString("bloqueada temporalmente")));
    }

    @And("I am told how long I must wait before trying again")
    public void seMeInformaElTiempoQueDeboEsperarAntesDeIntentarDeNuevo() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elMensaje(), containsString("15 minutos")));
    }

    private static String credencial(String clave) {
        String valor = System.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(clave);
        }
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Defina " + clave + " (variable de entorno o -D)");
        }
        return valor;
    }
}