package co.edu.udea.automation.backendbank.moduloBackendBank.tasks;

import io.restassured.http.ContentType;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

// Depósito en dos pasos, con el token del ingreso:
// - preparar: POST /cuentas/deposito (200, "confirme el depósito"), no mueve dinero.
// - confirmar: POST /cuentas/deposito/confirmacion (201), acredita el monto.
// El monto va sin comillas, igual que en el cuerpo del servicio, para poder probar valores inválidos.
public class Depositar implements Task {

    private static final String PREPARACION = "/cuentas/deposito";
    private static final String CONFIRMACION = "/cuentas/deposito/confirmacion";

    private final String ruta;
    private final String numeroCuenta;
    private final String monto;

    public Depositar(String ruta, String numeroCuenta, String monto) {
        this.ruta = ruta;
        this.numeroCuenta = numeroCuenta;
        this.monto = monto;
    }

    public static Depositar preparar(String numeroCuenta, String monto) {
        return Tasks.instrumented(Depositar.class, PREPARACION, numeroCuenta, monto);
    }

    public static Depositar confirmar(String numeroCuenta, String monto) {
        return Tasks.instrumented(Depositar.class, CONFIRMACION, numeroCuenta, monto);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        String token = actor.recall("token");
        String cuerpo = """
                {
                  "numeroCuenta": "%s",
                  "monto": %s
                }
                """.formatted(numeroCuenta, monto);
        actor.attemptsTo(
                Post.to(ruta)
                        .with(solicitud -> {
                            solicitud.contentType(ContentType.JSON).body(cuerpo);
                            if (token != null && !token.isBlank()) {
                                solicitud.header("Authorization", "Bearer " + token);
                            }
                            return solicitud;
                        }));
    }
}
