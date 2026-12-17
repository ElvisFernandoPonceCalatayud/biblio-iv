package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema09InteraccionesWebTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("http://localhost:8080/");
    }

    @Test
    @DisplayName("Filtra sesiones escribiendo en el buscador y limpia el campo")
    void escribirBuscarYLimpiar() {
        WebElement buscar = driver.findElement(By.id("buscar"));
        buscar.sendKeys("selenium");
        assertEquals("selenium", buscar.getDomProperty("value"));
        List<WebElement> filtradas = driver.findElements(By.cssSelector("#grid-sesiones .tarjeta"));
        assertTrue(filtradas.size() >= 1 && filtradas.size() < 16);

        buscar.clear();
        buscar.sendKeys("junit");
        buscar.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        assertEquals(16, driver.findElements(By.cssSelector("#grid-sesiones .tarjeta")).size());
    }

    @Test
    @DisplayName("Hace clic en una tarjeta y cierra el modal")
    void hacerClicAbrirYCerrarModal() {
        WebElement tarjeta10 = driver.findElement(By.cssSelector(".tarjeta[data-numero='10']"));
        tarjeta10.click();

        WebElement modal = driver.findElement(By.cssSelector("#modal-fondo.abierto #modal"));
        assertTrue(modal.isDisplayed());
        assertTrue(driver.findElement(By.id("modal-titulo")).getText().contains("Localizadores relativos"));

        driver.findElement(By.id("modal-cerrar")).click();
        assertTrue(driver.findElements(By.cssSelector("#modal-fondo.abierto")).isEmpty());
    }

    @Test
    @DisplayName("Selecciona opciones y envia el formulario de practica")
    void seleccionarYEnviarFormulario() {
        String ruta = System.getProperty("user.dir") + "/docs/sesiones/codigo/tema09-formulario-practica.html";
        driver.get("file:///" + ruta.replace("\\", "/"));

        WebElement nombre = driver.findElement(By.id("nombre"));
        nombre.sendKeys("Ana Torres");

        Select libro = new Select(driver.findElement(By.id("libro")));
        libro.selectByValue("testing");
        assertEquals("Testing de Software", libro.getFirstSelectedOption().getText());

        driver.findElement(By.cssSelector("input[name='turno'][value='tarde']")).click();
        driver.findElement(By.id("acepto")).click();
        assertTrue(driver.findElement(By.id("acepto")).isSelected());

        driver.findElement(By.id("btn-registrar")).submit();
        assertTrue(driver.findElement(By.id("resultado")).getText().contains("Ana Torres"));
    }
}