package co.edu.udea.automation.backendbank.moduloBackendBank.stepdefinitions;

import co.edu.udea.automation.backendbank.moduloBackendBank.models.Cliente;
import co.edu.udea.automation.backendbank.moduloBackendBank.questions.RespuestaDelServicio;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.CrearCuenta;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.IngresarAlBanco;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.RegistrarCliente;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;

public class CreacionDeCuentaStepDefinition {

    private static final String CUSTOMER = "customer";
    /** Máximo de cuentas activas por perfil definido por el banco. */
    private static final int MAX_CUENTAS_ACTIVAS = 3;
    private static final int INTENTOS_PARA_BLOQUEAR = 3;
    private static final String NUMERO_CUENTA_PATTERN = "\\d{10}";

    private static final String CUENTA_CREADA = "cuenta creada exitosamente";
    private static final String LIMITE_CUENTAS = "ha alcanzado el número máximo de cuentas activas vinculadas a un perfil";
    private static final String PERFIL_BLOQUEADO = "su perfil está bloqueado";
    private static final String SIN_VALIDACION =
            "debe hacer el proceso de validación como cliente antes de poder obtener algún servicio";
    private static final String PROBLEMA_TECNICO =
            "hay un problema técnico temporal, por favor intente el proceso más tarde";
    private static final String USUARIO_BLOQUEADO = "su usuario está bloqueado y debe contactar al banco";

    /** Números de cuenta ya asignados al cliente en este escenario, para comprobar que no se repiten. */
    private final Set<String> cuentasDelCliente = new HashSet<>();

    private Actor customer() {
        return OnStage.theActorCalled(CUSTOMER);
    }

    @Given("^I am a customer with a validated identity(?: in the system)?$")
    public void iAmACustomerWithAValidatedIdentity() {
        // Un cliente recién registrado queda activo, es decir, con la identidad validada.
        Cliente cliente = Cliente.aleatorio();
        customer().remember("cliente", cliente);
        customer().attemptsTo(RegistrarCliente.conLosDatos(cliente));
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(201)),
                seeThat(RespuestaDelServicio.elEstado(), equalTo("activo")));

        customer().attemptsTo(IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), cliente.contrasena()));
        customer().should(seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)));
    }

    @Given("I am a customer without a validated identity")
    public void iAmACustomerWithoutAValidatedIdentity() {
        // Escenario @manual: la API no permite dejar un cliente pendiente de validación.
    }

    @And("I have not reached the allowed account limit")
    public void iHaveNotReachedTheAllowedAccountLimit() {
        // El cliente se acaba de registrar: no tiene cuentas, así que está por debajo del límite.
    }

    @And("I already have the maximum number of active accounts allowed")
    public void iAlreadyHaveTheMaximumNumberOfActiveAccountsAllowed() {
        for (int cuenta = 1; cuenta <= MAX_CUENTAS_ACTIVAS; cuenta++) {
            customer().attemptsTo(CrearCuenta.paraElClienteAutenticado());
            customer().should(
                    seeThat(RespuestaDelServicio.elCodigo(), equalTo(201)),
                    seeThat(RespuestaDelServicio.elEstado(), equalTo("activo")));
            cuentasDelCliente.add(customer().recall("numeroCuenta"));
        }
        customer().should(seeThat("las cuentas activas del cliente",
                actor -> cuentasDelCliente, hasSize(MAX_CUENTAS_ACTIVAS)));
    }

    @And("my profile is blocked")
    public void myProfileIsBlocked() {
        // Con la sesión ya abierta, tres contraseñas incorrectas bloquean el perfil.
        // El token obtenido antes sigue vigente, así que la solicitud llega al backend como cliente bloqueado.
        Cliente cliente = customer().recall("cliente");
        for (int intento = 1; intento <= INTENTOS_PARA_BLOQUEAR; intento++) {
            customer().attemptsTo(IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), "Clave-Incorrecta-1"));
        }
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(403)),
                seeThat(RespuestaDelServicio.elMensaje(), equalTo(USUARIO_BLOQUEADO)));
    }

    @When("I request to open a new financial account")
    public void iRequestToOpenANewFinancialAccount() {
        customer().attemptsTo(CrearCuenta.paraElClienteAutenticado());
    }

    @Then("the system creates the account successfully with an active status")
    public void theSystemCreatesTheAccountSuccessfullyWithAnActiveStatus() {
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(201)),
                seeThat(RespuestaDelServicio.elMensaje(), equalTo(CUENTA_CREADA)),
                seeThat(RespuestaDelServicio.elEstado(), equalTo("activo")));
    }

    @And("it assigns a unique account number linked to my profile as the owner")
    public void itAssignsAUniqueAccountNumberLinkedToMyProfileAsTheOwner() {
        String primera = customer().recall("numeroCuenta");
        customer().should(
                seeThat(RespuestaDelServicio.elCampo("numeroCuenta"), numeroDeDiezDigitos()),
                seeThat(RespuestaDelServicio.elCampo("idCliente"), equalTo((String) customer().recall("idCliente"))));

        // Unicidad: una segunda cuenta del mismo cliente recibe un número diferente.
        customer().attemptsTo(CrearCuenta.paraElClienteAutenticado());
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(201)),
                seeThat(RespuestaDelServicio.elCampo("numeroCuenta"), not(equalTo(primera))));

        // Se vuelve a dejar como cuenta de referencia la primera, que es la del escenario.
        customer().remember("numeroCuenta", primera);
    }

    @And("the initial balance is set to zero")
    public void theInitialBalanceIsSetToZero() {
        customer().should(seeThat(RespuestaDelServicio.elMonto("saldo"), comparesEqualTo(BigDecimal.ZERO)));
    }

    @Then("the system rejects the creation request")
    public void theSystemRejectsTheCreationRequest() {
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(403)),
                seeThat(RespuestaDelServicio.elCampo("idCuenta"), nullValue(String.class)));
    }

    @Then("the account is not created on my profile")
    public void theAccountIsNotCreatedOnMyProfile() {
        // Escenario @manual: la falla del motor de generación no se puede forzar.
        customer().should(seeThat(RespuestaDelServicio.elCodigo(), equalTo(503)));
    }

    @And("I am told that I must complete the customer validation process before I can use any service")
    public void iAmToldThatIMustCompleteTheCustomerValidationProcess() {
        customer().should(seeThat(RespuestaDelServicio.elMensaje(), equalTo(SIN_VALIDACION)));
    }

    @And("I am told that I have reached the maximum number of active accounts linked to a profile")
    public void iAmToldThatIHaveReachedTheMaximumNumberOfActiveAccounts() {
        customer().should(seeThat(RespuestaDelServicio.elMensaje(), equalTo(LIMITE_CUENTAS)));
    }

    @And("I am told that my profile is blocked")
    public void iAmToldThatMyProfileIsBlocked() {
        customer().should(seeThat(RespuestaDelServicio.elMensaje(), equalTo(PERFIL_BLOQUEADO)));
    }

    @And("I am told that there is a temporary technical problem and that I should try again later")
    public void iAmToldThatThereIsATemporaryTechnicalProblem() {
        customer().should(seeThat(RespuestaDelServicio.elMensaje(), equalTo(PROBLEMA_TECNICO)));
    }

    private static Matcher<String> numeroDeDiezDigitos() {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(String numero) {
                return numero != null && numero.matches(NUMERO_CUENTA_PATTERN);
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("un número de cuenta de 10 dígitos");
            }
        };
    }
}
