package co.edu.udea.automation.backendbank.moduloBackendBank.tasks;

import io.restassured.http.ContentType;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Patch;

// PATCH /clientes/{idCliente}/estado. Requiere el token de un ADMINISTRADOR.
public class CambiarEstadoDelCliente implements Task {

    private final String idCliente;
    private final String estado;
    private final String motivo;
    private final String token;

    public CambiarEstadoDelCliente(String idCliente, String estado, String motivo, String token) {
        this.idCliente = idCliente;
        this.estado = estado;
        this.motivo = motivo;
        this.token = token;
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        String cuerpo = """
                {
                  "estado": "%s",
                  "motivo": "%s"
                }
                """.formatted(estado, motivo);
        actor.attemptsTo(
                Patch.to("/clientes/" + idCliente + "/estado")
                        .with(solicitud -> solicitud
                                .contentType(ContentType.JSON)
                                .header("Authorization", "Bearer " + token)
                                .body(cuerpo)));
    }

    public static CambiarEstadoDelCliente a(String idCliente, String estado, String motivo, String token) {
        return Tasks.instrumented(CambiarEstadoDelCliente.class, idCliente, estado, motivo, token);
    }
}
