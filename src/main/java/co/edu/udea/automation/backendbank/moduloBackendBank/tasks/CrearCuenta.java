package co.edu.udea.automation.backendbank.moduloBackendBank.tasks;

import io.restassured.http.ContentType;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

// POST /cuentas, sin cuerpo y con el token del ingreso. Si se crea (201) el actor recuerda
// el id y el número. La cuenta nace activa y con saldo 0; máximo 3 cuentas activas por cliente.
public class CrearCuenta implements Task {

    @Override
    public <T extends Actor> void performAs(T actor) {
        String token = actor.recall("token");
        actor.attemptsTo(
                Post.to("/cuentas")
                        .with(solicitud -> {
                            solicitud.contentType(ContentType.JSON);
                            if (token != null && !token.isBlank()) {
                                solicitud.header("Authorization", "Bearer " + token);
                            }
                            return solicitud;
                        }));
        if (SerenityRest.lastResponse().statusCode() == 201) {
            actor.remember("idCuenta", SerenityRest.lastResponse().jsonPath().getString("idCuenta"));
            actor.remember("numeroCuenta", SerenityRest.lastResponse().jsonPath().getString("numeroCuenta"));
        }
    }

    public static CrearCuenta paraElClienteAutenticado() {
        return Tasks.instrumented(CrearCuenta.class);
    }
}
