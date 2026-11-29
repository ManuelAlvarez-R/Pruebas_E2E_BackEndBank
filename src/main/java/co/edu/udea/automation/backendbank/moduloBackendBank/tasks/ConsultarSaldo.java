package co.edu.udea.automation.backendbank.moduloBackendBank.tasks;

import io.restassured.http.ContentType;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

//post /cuentas/saldo Requiere sesión: se envía el token en el encabezado Authorization.
public class ConsultarSaldo implements Task {

    private final String idCuenta;
    private final String token;

    public ConsultarSaldo(String idCuenta, String token) {
        this.idCuenta = idCuenta;
        this.token = token;
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                Post.to("/cuentas/saldo")
                        .with(solicitud -> solicitud
                                .contentType(ContentType.JSON)
                                .header("Authorization", "Bearer " + token)
                                .body("{\"idCuenta\": \"" + idCuenta + "\"}")));
    }

    public static ConsultarSaldoPaso deLaCuenta(String idCuenta) {
        return new ConsultarSaldoPaso(idCuenta);
    }

    //paso intermedio para poder escribir: ConsultarSaldo.deLaCuenta(id).conElToken(token)
    public static class ConsultarSaldoPaso {
        private final String idCuenta;

        private ConsultarSaldoPaso(String idCuenta) {
            this.idCuenta = idCuenta;
        }

        public ConsultarSaldo conElToken(String token) {
            return Tasks.instrumented(ConsultarSaldo.class, idCuenta, token);
        }
    }
}