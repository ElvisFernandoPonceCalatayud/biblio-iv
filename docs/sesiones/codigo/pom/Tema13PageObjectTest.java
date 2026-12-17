package pe.edu.iesptecnojuliaca.biblio.selenium.pom;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema13PageObjectTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("http://localhost:8080/");
    }

    @Test
    @DisplayName("Abre y cierra el detalle de la sesion 10 usando Page Objects")
    void abrirDetalleSesionConPageObject() {
        PanelSesionesPage panel = new PanelSesionesPage(driver);
        assertEquals("Ruta de aprendizaje", panel.tituloSeccion());
        assertEquals(16, panel.cantidadTarjetas());

        SesionDetallePage detalle = panel.abrirSesion(10);
        assertTrue(detalle.titulo().contains("Localizadores relativos"));
        assertTrue(detalle.temas().contains("Select"));

        detalle.cerrar();
        assertTrue(driver.findElements(By.id("modal")).stream().noneMatch(e -> e.isDisplayed()));
    }

    @Test
    @DisplayName("Filtra sesiones desde el Page Object del panel")
    void filtrarSesionesConPageObject() {
        PanelSesionesPage panel = new PanelSesionesPage(driver);
        panel.buscar("TestNG");
        assertEquals(1, panel.cantidadTarjetas());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}