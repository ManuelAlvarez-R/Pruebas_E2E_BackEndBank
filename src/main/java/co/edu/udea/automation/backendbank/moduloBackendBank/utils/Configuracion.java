package co.edu.udea.automation.backendbank.moduloBackendBank.utils;

import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import net.thucydides.model.util.EnvironmentVariables;

public class Configuracion {

    private static final String URL_BASE = "backendbank.base.url";

    private Configuracion() {
    }

    public static String urlBase() {
        EnvironmentVariables variables = SystemEnvironmentVariables.currentEnvironmentVariables();
       
        String directa = variables.getProperty(URL_BASE);
        if (directa != null && !directa.isBlank()) {
            return directa;
        }
        
        return EnvironmentSpecificConfiguration.from(variables)
                .getOptionalProperty(URL_BASE)
                .orElseThrow(() -> new IllegalStateException("Falta la propiedad " + URL_BASE + " en serenity.conf"));
    }
}