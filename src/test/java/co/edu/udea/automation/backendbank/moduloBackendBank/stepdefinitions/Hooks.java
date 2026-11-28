package co.edu.udea.automation.backendbank.moduloBackendBank.stepdefinitions;

import co.edu.udea.automation.backendbank.moduloBackendBank.utils.Configuracion;
import io.cucumber.java.Before;
import net.serenitybdd.screenplay.actors.Cast;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;

/** Se ejecuta antes de cada escenario: arma el "escenario" donde actúan los actores. */
public class Hooks {

    @Before
    public void prepararElEscenario() {
        // Todos los actores pueden llamar a la API del backend en la URL de serenity.conf.
        OnStage.setTheStage(Cast.whereEveryoneCan(CallAnApi.at(Configuracion.urlBase())));
    }
}