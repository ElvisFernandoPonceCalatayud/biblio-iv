package pe.edu.iesptecnojuliaca.biblio.selenium.semana08;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import pe.edu.iesptecnojuliaca.biblio.selenium.common.DriverConfig;
import pe.edu.iesptecnojuliaca.biblio.selenium.common.ScreenshotHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Semana 08 - Primer script Selenium WebDriver.
 * Levanta la app real en puerto aleatorio (RANDOM_PORT) y valida la página principal.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("Semana 08 - Primer script Selenium (home Henvi)")
class PrimerScriptSeleniumTest {

    @LocalServerPort
    private int port;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = DriverConfig.createChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Abre home, verifica título/marca/catálogo y guarda captura")
    void debeCargarHomeYMostrarCatalogo() {
        String baseUrl = "http://localhost:" + port;
        driver.get(baseUrl + "/");

        // Título
        String title = driver.getTitle();
        assertNotNull(title);
        assertTrue(title.toLowerCase().contains("henvi"), "El título debe contener 'Henvi'. Título real: " + title);

        // Marca visible (hero kicker contiene "Grupo Henvi")
        WebElement kicker = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("heroKicker")));
        assertTrue(kicker.getText().contains("Grupo Henvi"),
                "Debe mostrarse la marca 'Grupo Henvi'. Texto real: " + kicker.getText());

        // Catálogo visible (sección + grid y al menos una tarjeta renderizada por JS)
        WebElement catalogo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("catalogo")));
        assertTrue(catalogo.isDisplayed(), "La sección de catálogo debe ser visible");

        WebElement primeraCard = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='moto-card']")));
        assertTrue(primeraCard.isDisplayed(), "Debe mostrarse al menos una tarjeta de moto en el catálogo");

        // Captura
        Path captura = ScreenshotHelper.takeScreenshot(driver, "semana08-home-catalogo");
        assertTrue(Files.exists(captura), "La captura debe existir: " + captura);
        assertTrue(captura.toFile().length() > 0, "La captura no debe estar vacía");
        System.out.println("[SELENIUM] Captura guardada en: " + captura.toAbsolutePath());
        System.out.println("[SELENIUM] Título: " + title);
    }
}
