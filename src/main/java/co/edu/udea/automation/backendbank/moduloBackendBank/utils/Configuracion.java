package co.edu.udea.automation.backendbank.moduloBackendBank.utils;

import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import net.thucydides.model.util.EnvironmentVariables;

/** Lee la URL del backend desde serenity.conf (o desde -D en la línea de comandos). */
public class Configuracion {

    private static final String URL_BASE = "backendbank.base.url";

    private Configuracion() {
    }

    public static String urlBase() {
        EnvironmentVariables variables = SystemEnvironmentVariables.currentEnvironmentVariables();
        // 1) Si llega por -D (gradle test -Dbackendbank.base.url=...), esa URL manda.
        String directa = variables.getProperty(URL_BASE);
        if (directa != null && !directa.isBlank()) {
            return directa;
        }
        // 2) Si no, la del bloque "environments" de serenity.conf (según -Denvironment=..., o "default").
        return EnvironmentSpecificConfiguration.from(variables)
                .getOptionalProperty(URL_BASE)
                .orElseThrow(() -> new IllegalStateException("Falta la propiedad " + URL_BASE + " en serenity.conf"));
    }
}