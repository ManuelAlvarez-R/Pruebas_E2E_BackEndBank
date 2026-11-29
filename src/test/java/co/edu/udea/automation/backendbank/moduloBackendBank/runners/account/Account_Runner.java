package co.edu.udea.automation.backendbank.moduloBackendBank.runners.account;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
        features = "src/test/resources/features/account",
        glue = "co.edu.udea.automation.backendbank.moduloBackendBank.stepdefinitions",
        snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class Account_Runner {
}
