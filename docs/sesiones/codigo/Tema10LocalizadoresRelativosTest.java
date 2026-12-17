package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.locators.RelativeLocator;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema10LocalizadoresRelativosTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        String ruta = System.getProperty("user.dir") + "/docs/sesiones/codigo/tema10-ubicacion-relativa.html";
        driver.get("file:///" + ruta.replace("\\", "/"));
    }

    @Test
    @DisplayName("Localiza el input a la derecha de la etiqueta Apellidos")
    void localizarInputALaDerechaDeEtiqueta() {
        WebElement etiqueta = driver.findElement(By.xpath("//label[text()='Apellidos']"));
        WebElement input = driver.findElement(
                RelativeLocator.with(By.tagName("input")).toRightOf(etiqueta));
        assertEquals("apellidos", input.getDomAttribute("name"));
    }

    @Test
    @DisplayName("Localiza controles arriba y abajo de la ayuda de carrera")
    void localizarElementosArribaYAbajo() {
        WebElement ayuda = driver.findElement(By.id("ayuda-carrera"));
        WebElement apellidos = driver.findElement(
                RelativeLocator.with(By.tagName("input")).above(ayuda));
        WebElement estado = driver.findElement(
                RelativeLocator.with(By.id("estado")).below(ayuda));
        assertEquals("apellidos", apellidos.getDomAttribute("name"));
        assertTrue(estado.isDisplayed());
    }

    @Test
    @DisplayName("Localiza el boton Cancelar debajo de Guardar")
    void localizarBotonDebajoDeOtro() {
        WebElement guardar = driver.findElement(By.id("guardar"));
        WebElement cancelar = driver.findElement(
                RelativeLocator.with(By.tagName("button")).below(guardar));
        assertEquals("cancelar", cancelar.getDomAttribute("id"));
    }

    @Test
    @DisplayName("Selecciona una carrera por texto, valor e indice")
    void seleccionarCarreraConSelect() {
        Select carrera = new Select(driver.findElement(By.id("carrera")));
        carrera.selectByVisibleText("Contabilidad");
        assertEquals("cont", carrera.getFirstSelectedOption().getDomAttribute("value"));

        carrera.selectByValue("enfer");
        assertEquals("Enfermeria", carrera.getFirstSelectedOption().getText());

        carrera.selectByIndex(1);
        assertEquals("dsi", carrera.getFirstSelectedOption().getDomAttribute("value"));

        List<WebElement> opciones = carrera.getOptions();
        assertEquals(4, opciones.size());
        assertTrue(carrera.isMultiple() == false);
    }
}