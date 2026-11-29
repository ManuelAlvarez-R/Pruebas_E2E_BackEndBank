package co.edu.udea.automation.backendbank.moduloBackendBank.questions;

import net.serenitybdd.rest.SerenityRest;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;

import java.math.BigDecimal;

public class RespuestaDelServicio {

    private RespuestaDelServicio() {
    }

    public static Question<Integer> elCodigo() {
        return pregunta("el código de la respuesta", () -> SerenityRest.lastResponse().statusCode());
    }

    public static Question<String> elMensaje() {
        return pregunta("el mensaje de la respuesta", () -> SerenityRest.lastResponse().jsonPath().getString("mensaje"));
    }

    public static Question<String> elEstado() {
        return pregunta("el estado que informa la respuesta", () -> SerenityRest.lastResponse().jsonPath().getString("estado"));
    }

    public static Question<String> elToken() {
        return pregunta("el token de la respuesta", () -> SerenityRest.lastResponse().jsonPath().getString("token"));
    }

    public static Question<String> elCampo(String jsonPath) {
        return pregunta("el campo " + jsonPath, () -> SerenityRest.lastResponse().jsonPath().getString(jsonPath));
    }

    public static Question<BigDecimal> elMonto(String jsonPath) {
        return pregunta("el monto " + jsonPath, () -> {
            String valor = SerenityRest.lastResponse().jsonPath().getString(jsonPath);
            return valor == null ? null : new BigDecimal(valor);
        });
    }

    private static <T> Question<T> pregunta(String descripcion, java.util.function.Supplier<T> lectura) {
        return new Question<>() {
            @Override
            public T answeredBy(Actor actor) {
                return lectura.get();
            }

            @Override
            public String toString() {
                return descripcion;
            }
        };
    }
}