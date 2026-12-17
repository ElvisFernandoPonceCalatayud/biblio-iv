package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema08LocalizadoresTradicionalesTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("http://localhost:8080/");
    }

    @Test
    @DisplayName("Localiza el campo de busqueda por ID")
    void localizarCampoBusquedaPorId() {
        WebElement buscar = driver.findElement(By.id("buscar"));
        assertTrue(buscar.isDisplayed());
        assertEquals("search", buscar.getDomAttribute("type"));
    }

    @Test
    @DisplayName("Localiza las 16 tarjetas con CSS y clase")
    void localizarTarjetasConCssYClase() {
        List<WebElement> tarjetas = driver.findElements(By.cssSelector("#grid-sesiones .tarjeta"));
        assertEquals(16, tarjetas.size());
        assertEquals("10", tarjetas.get(9).getDomAttribute("data-numero"));
    }

    @Test
    @DisplayName("Localiza el enlace de API libros por CSS")
    void localizarEnlaceApiLibros() {
        WebElement enlace = driver.findElement(By.cssSelector("header.nav a[href='/libros']"));
        assertEquals("API libros", enlace.getText().trim());
    }

    @Test
    @DisplayName("Localiza una tarjeta por XPath relativo usando su titulo")
    void localizarTarjetaPorXPathRelativo() {
        WebElement titulo = driver.findElement(
                By.xpath("//button[contains(@class,'tarjeta')][.//h3[contains(.,'Localizadores relativos')]]"));
        assertTrue(titulo.isDisplayed());
    }
}