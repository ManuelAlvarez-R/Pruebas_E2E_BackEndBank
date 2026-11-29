package co.edu.udea.automation.backendbank.moduloBackendBank.tasks;

import co.edu.udea.automation.backendbank.moduloBackendBank.models.Cliente;
import io.restassured.http.ContentType;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

//se usa como paso previo "Dado que estoy registrado en el banco"
public class RegistrarCliente implements Task {

    private final Cliente cliente;

    public RegistrarCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                Post.to("/clientes")
                        .with(solicitud -> solicitud
                                .contentType(ContentType.JSON)
                                .body(cliente.comoJson())));
        if (SerenityRest.lastResponse().statusCode() == 201) {
            actor.remember("idCliente", SerenityRest.lastResponse().jsonPath().getString("idCliente"));
        }
    }

    public static RegistrarCliente conLosDatos(Cliente cliente) {
        return Tasks.instrumented(RegistrarCliente.class, cliente);
    }
}
