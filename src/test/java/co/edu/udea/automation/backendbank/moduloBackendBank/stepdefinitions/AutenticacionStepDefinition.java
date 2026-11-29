package co.edu.udea.automation.backendbank.moduloBackendBank.stepdefinitions;

import co.edu.udea.automation.backendbank.moduloBackendBank.models.Cliente;
import co.edu.udea.automation.backendbank.moduloBackendBank.questions.RespuestaDelServicio;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.ConsultarSaldo;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.IngresarAlBanco;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.RegistrarCliente;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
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
}