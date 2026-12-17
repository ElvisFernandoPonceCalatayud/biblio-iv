package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ejemplo de configuracion Cross Browser para biblio-iv.
 * Requiere Selenium Java en el pom y la aplicacion iniciada en localhost:8080.
 */
class Tema07PruebasCrossBrowserTest {

    private static final String BASE_URL = "http://localhost:8080/";
    private WebDriver driver;

    private WebDriver crearDriver(String navegador, boolean headless) {
        switch (navegador.toLowerCase()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) chromeOptions.addArguments("--headless=new");
                return new ChromeDriver(chromeOptions);
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("-headless");
                return new FirefoxDriver(firefoxOptions);
            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless=new");
                return new EdgeDriver(edgeOptions);
            default:
                throw new IllegalArgumentException("Navegador no soportado: " + navegador);
        }
    }

    private void verificarTituloEn(String navegador) {
        driver = crearDriver(navegador, false);
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
        driver.get(BASE_URL);
        assertTrue(driver.getTitle().contains("BiblioTech"),
                "El titulo debe contener BiblioTech en " + navegador);
    }

    @Test
    @DisplayName("Cross browser - Chrome")
    void abrirBiblioTechEnChrome() {
        verificarTituloEn("chrome");
    }

    @Test
    @DisplayName("Cross browser - Firefox")
    void abrirBiblioTechEnFirefox() {
        verificarTituloEn("firefox");
    }

    @Test
    @DisplayName("Cross browser - Edge")
    void abrirBiblioTechEnEdge() {
        verificarTituloEn("edge");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}