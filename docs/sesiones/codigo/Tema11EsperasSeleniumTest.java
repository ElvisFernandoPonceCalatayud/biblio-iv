package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema11EsperasSeleniumTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        driver.get("http://localhost:8080/");
    }

    @Test
    @DisplayName("Espera explicita: titulo visible y clickeable")
    void esperaExplicitaDeTituloYTarjeta() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement titulo = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("titulo-sesiones")));
        assertEquals("Ruta de aprendizaje", titulo.getText());

        WebElement tarjeta = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector(".tarjeta[data-numero='1']")));
        tarjeta.click();

        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#modal-fondo.abierto #modal")));
        assertTrue(modal.isDisplayed());
    }

    @Test
    @DisplayName("Espera fluida: espera el modal con polling e ignorando NoSuchElementException")
    void esperaFluidaConPolling() {
        driver.findElement(By.cssSelector(".tarjeta[data-numero='5']")).click();

        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(NoSuchElementException.class);

        Function<WebDriver, WebElement> modalVisible = d -> {
            WebElement modal = d.findElement(By.cssSelector("#modal-fondo.abierto #modal"));
            return modal.isDisplayed() ? modal : null;
        };

        WebElement modal = fluentWait.until(modalVisible);
        assertTrue(modal.getText().contains("Newman"));
    }

    @Test
    @DisplayName("Espera explicita de texto tras filtrar sesiones")
    void esperaDeTextoTrasFiltrar() {
        driver.findElement(By.id("buscar")).sendKeys("TestNG");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        boolean visible = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".tarjeta[data-numero='14']"))).isDisplayed();
        assertTrue(visible);
    }
}