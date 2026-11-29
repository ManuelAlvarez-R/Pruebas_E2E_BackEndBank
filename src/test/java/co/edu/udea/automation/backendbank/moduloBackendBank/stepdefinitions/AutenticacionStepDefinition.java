package co.edu.udea.automation.backendbank.moduloBackendBank.stepdefinitions;

import co.edu.udea.automation.backendbank.moduloBackendBank.models.Cliente;
import co.edu.udea.automation.backendbank.moduloBackendBank.questions.RespuestaDelServicio;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.ConsultarSaldo;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.IngresarAlBanco;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.RegistrarCliente;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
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

// HU 1.4: Autenticarse en el sistema
public class AutenticacionStepDefinition {

    private static final int INTENTOS_MAXIMOS = 3;

    private Cliente cliente;

    @Dado("que estoy registrado en el banco")
    public void queEstoyRegistradoEnElBanco() {
        cliente = Cliente.aleatorio();
        OnStage.theActorCalled("Cliente").attemptsTo(RegistrarCliente.conLosDatos(cliente));
    }

    @Y("mi estado es activo")
    public void miEstadoEsActivo() {
        // La respuesta del registro es la última que recibió el actor: confirma el estado de partida.
        OnStage.theActorInTheSpotlight().should(seeThat(RespuestaDelServicio.elEstado(), equalTo("activo")));
    }

    @Cuando("ingreso mi usuario y contraseña correctos")
    public void ingresoMiUsuarioYContrasenaCorrectos() {
        OnStage.theActorInTheSpotlight().attemptsTo(
                IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), cliente.contrasena()));
    }

    @Cuando("ingreso mi usuario correcto junto con una contraseña incorrecta")
    public void ingresoMiUsuarioCorrectoJuntoConUnaContrasenaIncorrecta() {
        OnStage.theActorInTheSpotlight().attemptsTo(
                IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), "ContrasenaIncorrecta99"));
    }

    @Entonces("ingreso al banco")
    public void ingresoAlBanco() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)),
                seeThat(RespuestaDelServicio.elToken(), not(isEmptyOrNullString())));
    }

    @Y("puedo usar los servicios que me corresponden")
    public void puedoUsarLosServiciosQueMeCorresponden() {
        String token = OnStage.theActorInTheSpotlight().asksFor(RespuestaDelServicio.elToken());
        OnStage.theActorInTheSpotlight().attemptsTo(
                ConsultarSaldo.deLaCuenta(UUID.randomUUID().toString()).conElToken(token));
        OnStage.theActorInTheSpotlight().should(seeThat(RespuestaDelServicio.elCodigo(), not(equalTo(401))));
    }

    @Entonces("se rechaza el acceso")
    public void seRechazaElAcceso() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elCodigo(), allOf(greaterThanOrEqualTo(400), lessThan(500))),
                seeThat(RespuestaDelServicio.elToken(), isEmptyOrNullString()));
    }

    @Y("se me informa que el usuario o la contraseña son inválidos")
    public void seMeInformaQueElUsuarioOLaContrasenaSonInvalidos() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elMensaje(), equalTo("el usuario o la contraseña son inválidos")));
    }

    @Y("he ingresado usuario o contraseña incorrectos de forma consecutiva superando el número máximo de intentos permitidos")
    public void heIngresadoUsuarioOContrasenaIncorrectosDeFormaConsecutiva() {
        for (int intento = 1; intento <= INTENTOS_MAXIMOS; intento++) {
            OnStage.theActorInTheSpotlight().attemptsTo(
                    IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), "ContrasenaIncorrecta99"));
        }
    }

    @Cuando("intento ingresar nuevamente")
    public void intentoIngresarNuevamente() {
        OnStage.theActorInTheSpotlight().attemptsTo(
                IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), cliente.contrasena()));
    }

    @Entonces("mi usuario queda bloqueado temporalmente")
    public void miUsuarioQuedaBloqueadoTemporalmente() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(423)),
                seeThat(RespuestaDelServicio.elMensaje(), containsString("bloqueada temporalmente")));
    }

    @Y("se me informa el tiempo que debo esperar antes de intentar de nuevo")
    public void seMeInformaElTiempoQueDeboEsperarAntesDeIntentarDeNuevo() {
        OnStage.theActorInTheSpotlight().should(
                seeThat(RespuestaDelServicio.elMensaje(), containsString("15 minutos")));
    }
}