package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class Tema12ExcepcionesSeleniumTest {

    private WebDriver driver;
    private Path carpetaEvidencias;

    @BeforeEach
    void setUp() throws IOException {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("http://localhost:8080/");
        carpetaEvidencias = Path.of("target", "evidencias");
        Files.createDirectories(carpetaEvidencias);
    }

    @Test
    @DisplayName("NoSuchElementException: detecta un localizador inexistente")
    void capturarNoSuchElementException() {
        try {
            driver.findElement(By.id("elemento-que-no-existe"));
            fail("Se esperaba NoSuchElementException");
        } catch (NoSuchElementException e) {
            assertTrue(e.getMessage().contains("elemento-que-no-existe"));
        }
    }

    @Test
    @DisplayName("TimeoutException: espera un elemento ausente y captura evidencia")
    void capturarTimeoutExceptionConEvidencia() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(2));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("modal-inexistente")));
            fail("Se esperaba TimeoutException");
        } catch (TimeoutException e) {
            guardarEvidencia("timeout-modal-inexistente");
        }
    }

    @Test
    @DisplayName("ElementNotInteractableException: intenta escribir en un campo oculto")
    void capturarElementNotInteractableException() {
        WebElement oculto = driver.findElement(By.id("modal-fondo"));
        try {
            oculto.sendKeys("texto");
            fail("Se esperaba ElementNotInteractableException");
        } catch (ElementNotInteractableException e) {
            assertFalse(oculto.isDisplayed());
        }
    }

    @Test
    @DisplayName("StaleElementReferenceException: re-localiza el elemento tras refrescar")
    void reintentarElementoObsoleto() {
        WebElement tarjeta = driver.findElement(By.cssSelector(".tarjeta[data-numero='1']"));
        driver.navigate().refresh();

        boolean recuperado = false;
        for (int intento = 1; intento <= 3; intento++) {
            try {
                tarjeta.click();
                recuperado = true;
                break;
            } catch (StaleElementReferenceException e) {
                tarjeta = driver.findElement(By.cssSelector(".tarjeta[data-numero='1']"));
            }
        }
        assertTrue(recuperado, "La tarjeta debio re-localizarse tras el refresh");
    }

    private void guardarEvidencia(String nombre) {
        try {
            byte[] captura = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);
            Path archivo = carpetaEvidencias.resolve(nombre + ".png");
            Files.write(archivo, captura);
            assertNotNull(archivo);
        } catch (IOException io) {
            throw new RuntimeException("No se pudo guardar la evidencia", io);
        }
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}