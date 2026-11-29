package co.edu.udea.automation.backendbank.moduloBackendBank.tasks;

import io.restassured.http.ContentType;
import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.rest.interactions.Post;

//post /clientes/ingreso HU 1.4 autenticarse en el sistema
public class IngresarAlBanco implements Task {

    private final String usuario;
    private final String contrasena;

    public IngresarAlBanco(String usuario, String contrasena) {
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        String cuerpo = """
                {
                  "usuario": "%s",
                  "contrasena": "%s"
                }
                """.formatted(usuario, contrasena);
        actor.attemptsTo(
                Post.to("/clientes/ingreso")
                        .with(solicitud -> solicitud
                                .contentType(ContentType.JSON)
                                .body(cuerpo)));
        if (SerenityRest.lastResponse().statusCode() == 200) {
            actor.remember("token", SerenityRest.lastResponse().jsonPath().getString("token"));
        }
    }

    public static IngresarAlBanco conUsuarioYContrasena(String usuario, String contrasena) {
        return Tasks.instrumented(IngresarAlBanco.class, usuario, contrasena);
    }
}