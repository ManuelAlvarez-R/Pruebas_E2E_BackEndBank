package co.edu.udea.automation.backendbank.moduloBackendBank.stepdefinitions.deposit;

import co.edu.udea.automation.backendbank.moduloBackendBank.models.Cliente;
import co.edu.udea.automation.backendbank.moduloBackendBank.questions.RespuestaDelServicio;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.ConsultarSaldo;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.CrearCuenta;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.Depositar;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.IngresarAlBanco;
import co.edu.udea.automation.backendbank.moduloBackendBank.tasks.RegistrarCliente;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.actors.OnStage;

import java.math.BigDecimal;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;

public class Deposit_StepDefinition {

    /** Saldo con el que se deja la cuenta antes del escenario. */
    private static final String SALDO_INICIAL = "100000";
    /** Monto que se deposita en el escenario. */
    private static final String MONTO_DEPOSITO = "50000";

    private static final String CONFIRME_DEPOSITO = "confirme el depósito";
    private static final String CONSTANCIA_DEPOSITO = "constancia de depósito";

    private Actor customer() {
        return OnStage.theActorInTheSpotlight();
    }

    @Given("I am an identified customer at the bank")
    public void iAmAnIdentifiedCustomerAtTheBank() {
        Cliente cliente = Cliente.aleatorio();
        Actor customer = OnStage.theActorCalled("customer");
        customer.remember("cliente", cliente);
        customer.attemptsTo(RegistrarCliente.conLosDatos(cliente));
        customer.should(seeThat(RespuestaDelServicio.elCodigo(), equalTo(201)));

        customer.attemptsTo(IngresarAlBanco.conUsuarioYContrasena(cliente.usuario(), cliente.contrasena()));
        customer.should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)),
                seeThat(RespuestaDelServicio.elCampo("token"), notNullValue(String.class)));
    }

    @And("the account is active")
    public void theAccountIsActive() {
        customer().attemptsTo(CrearCuenta.paraElClienteAutenticado());
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(201)),
                seeThat(RespuestaDelServicio.elEstado(), equalTo("activo")));
    }

    @And("the account belongs to the holder")
    public void theAccountBelongsToTheHolder() {
        String idCliente = customer().recall("idCliente");
        customer().should(seeThat(RespuestaDelServicio.elCampo("idCliente"), equalTo(idCliente)));
    }

    @And("the account has a balance")
    public void theAccountHasABalance() {
        String numeroCuenta = customer().recall("numeroCuenta");
        customer().attemptsTo(
                Depositar.preparar(numeroCuenta, SALDO_INICIAL),
                Depositar.confirmar(numeroCuenta, SALDO_INICIAL),
                consultarElSaldo());
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)),
                seeThat(RespuestaDelServicio.elMonto("saldo"), greaterThan(BigDecimal.ZERO)));
        customer().remember("saldoInicial", RespuestaDelServicio.elMonto("saldo").answeredBy(customer()));
    }

    @When("I request to deposit money into that account")
    public void iRequestToDepositMoneyIntoThatAccount() {
        customer().remember("montoDeposito", new BigDecimal(MONTO_DEPOSITO));
        String numeroCuenta = customer().recall("numeroCuenta");
        customer().attemptsTo(Depositar.preparar(numeroCuenta, MONTO_DEPOSITO));
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)),
                seeThat(RespuestaDelServicio.elMensaje(), equalTo(CONFIRME_DEPOSITO)));
    }

    @And("I am told that it belongs to the holder")
    public void iAmToldThatItBelongsToTheHolder() {
        Cliente titular = customer().recall("cliente");
        String numeroCuenta = customer().recall("numeroCuenta");
        customer().should(
                seeThat(RespuestaDelServicio.elCampo("numeroCuenta"), equalTo(numeroCuenta)),
                seeThat(RespuestaDelServicio.elCampo("nombrePropietario"), equalTo(titular.nombreComercial())),
                seeThat(RespuestaDelServicio.elMonto("monto"), comparesEqualTo(montoDeposito())));
    }

    @And("I hand over the money")
    public void iHandOverTheMoney() {
        String numeroCuenta = customer().recall("numeroCuenta");
        customer().attemptsTo(Depositar.confirmar(numeroCuenta, MONTO_DEPOSITO));
        // Se guarda la constancia porque los pasos siguientes hacen otras peticiones.
        customer().remember("constanciaDeposito", SerenityRest.lastResponse().asString());
    }

    @And("I do not hand over the money")
    public void iDoNotHandOverTheMoney() {
        // El cliente no confirma: no se llama a /cuentas/deposito/confirmacion.
    }

    @Then("the deposit is completed")
    public void theDepositIsCompleted() {
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(201)),
                seeThat(RespuestaDelServicio.elCampo("idTransaccion"), notNullValue(String.class)));
    }

    @And("the account balance increases by the deposited amount")
    public void theAccountBalanceIncreasesByTheDepositedAmount() {
        BigDecimal esperado = saldoInicial().add(montoDeposito());
        customer().should(seeThat(RespuestaDelServicio.elMonto("saldo"), comparesEqualTo(esperado)));

        customer().attemptsTo(consultarElSaldo());
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)),
                seeThat(RespuestaDelServicio.elMonto("saldo"), comparesEqualTo(esperado)));
    }

    @And("I receive a deposit receipt for the deposited amount")
    public void iReceiveADepositReceiptForTheDepositedAmount() {
        String numeroCuenta = customer().recall("numeroCuenta");
        customer().should(
                // El backend desplegado agrega el monto: "constancia de depósito por 50000.00".
                seeThat(constancia("mensaje"), startsWith(CONSTANCIA_DEPOSITO)),
                seeThat(constancia("numeroCuenta"), equalTo(numeroCuenta)),
                seeThat(montoDeLaConstancia(), comparesEqualTo(montoDeposito())));
    }

    @Then("the deposit is not made")
    public void theDepositIsNotMade() {
        // La última respuesta es la de la preparación: pide confirmación y no registra transacción.
        customer().should(
                seeThat(RespuestaDelServicio.elMensaje(), equalTo(CONFIRME_DEPOSITO)),
                seeThat(RespuestaDelServicio.elCampo("idTransaccion"), nullValue(String.class)));
    }

    @And("the account balance remains the same")
    public void theAccountBalanceRemainsTheSame() {
        customer().attemptsTo(consultarElSaldo());
        customer().should(
                seeThat(RespuestaDelServicio.elCodigo(), equalTo(200)),
                seeThat(RespuestaDelServicio.elMonto("saldo"), comparesEqualTo(saldoInicial())));
    }

    @And("I do not receive a deposit receipt")
    public void iDoNotReceiveADepositReceipt() {
        customer().should(seeThat(constanciaGuardada(), nullValue(String.class)));
    }

    private ConsultarSaldo consultarElSaldo() {
        String idCuenta = customer().recall("idCuenta");
        String token = customer().recall("token");
        return ConsultarSaldo.deLaCuenta(idCuenta).conElToken(token);
    }

    private BigDecimal saldoInicial() {
        return customer().recall("saldoInicial");
    }

    private BigDecimal montoDeposito() {
        return customer().recall("montoDeposito");
    }

    private static Question<String> constanciaGuardada() {
        return new Question<>() {
            @Override
            public String answeredBy(Actor actor) {
                return actor.recall("constanciaDeposito");
            }

            @Override
            public String toString() {
                return "la constancia de depósito";
            }
        };
    }

    private static Question<String> constancia(String campo) {
        return new Question<>() {
            @Override
            public String answeredBy(Actor actor) {
                return new JsonPath((String) actor.recall("constanciaDeposito")).getString(campo);
            }

            @Override
            public String toString() {
                return "el campo " + campo + " de la constancia";
            }
        };
    }

    private static Question<BigDecimal> montoDeLaConstancia() {
        return new Question<>() {
            @Override
            public BigDecimal answeredBy(Actor actor) {
                return new BigDecimal(new JsonPath((String) actor.recall("constanciaDeposito")).getString("monto"));
            }

            @Override
            public String toString() {
                return "el monto de la constancia";
            }
        };
    }
}
