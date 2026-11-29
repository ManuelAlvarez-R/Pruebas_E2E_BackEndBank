package co.edu.udea.automation.backendbank.moduloBackendBank.stepdefinitions.hooks;

import co.edu.udea.automation.backendbank.moduloBackendBank.utils.Configuracion;
import io.cucumber.java.Before;
import net.serenitybdd.screenplay.actors.Cast;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;

public class Hooks {

    @Before
    public void prepararElEscenario() {
        OnStage.setTheStage(Cast.whereEveryoneCan(CallAnApi.at(Configuracion.urlBase())));
    }
}