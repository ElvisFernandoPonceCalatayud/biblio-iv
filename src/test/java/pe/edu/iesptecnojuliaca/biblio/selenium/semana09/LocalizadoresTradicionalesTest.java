package pe.edu.iesptecnojuliaca.biblio.selenium.semana09;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import pe.edu.iesptecnojuliaca.biblio.selenium.common.DriverConfig;
import pe.edu.iesptecnojuliaca.biblio.selenium.common.ScreenshotHelper;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Semana 09 - Manejo de Elementos en Selenium WebDriver.
 * Demuestra los 6 localizadores tradicionales y operaciones basicas.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Semana 09 - Localizadores tradicionales y operaciones")
class LocalizadoresTradicionalesTest {

    @LocalServerPort
    private int port;

    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        driver = DriverConfig.createChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        baseUrl = "http://localhost:" + port;
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void clickSafe(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(element));
        try {
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    @Test
    @Order(1)
    @DisplayName("By.id + By.className + By.tagName en catalogo (home)")
    void localizadoresEnHomeYOperaciones() {
        driver.get(baseUrl + "/");

        // By.tagName: verificar encabezado principal h1
        WebElement h1 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
        assertTrue(h1.isDisplayed(), "El h1 debe ser visible");
        assertTrue(h1.getText().toLowerCase().contains("motocicleta"), "El h1 debe hablar de motocicletas: " + h1.getText());

        // By.id: campo de busqueda (sendKeys, clear, getAttribute, isDisplayed, isEnabled)
        WebElement filtroTexto = wait.until(ExpectedConditions.elementToBeClickable(By.id("filtroTexto")));
        assertTrue(filtroTexto.isDisplayed(), "El buscador debe ser visible");
        assertTrue(filtroTexto.isEnabled(), "El buscador debe estar habilitado");
        filtroTexto.sendKeys("NS200");
        assertEquals("NS200", filtroTexto.getAttribute("value"), "sendKeys debe escribir en el input");
        filtroTexto.clear();
        assertEquals("", filtroTexto.getAttribute("value"), "clear debe limpiar el input");
        filtroTexto.sendKeys("Pulsar");

        // By.id: select de marca + click en boton aplicar
        WebElement filtroMarca = driver.findElement(By.id("filtroMarca"));
        filtroMarca.findElement(By.cssSelector("option[value='Bajaj Pulsar']")).click();
        assertEquals("Bajaj Pulsar", filtroMarca.getAttribute("value"));

        WebElement btnAplicar = driver.findElement(By.id("btnAplicarFiltros"));
        assertTrue(btnAplicar.isEnabled());
        clickSafe(btnAplicar); // operacion click

        // Esperar tarjetas renderizadas
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='moto-card']")));

        // By.className: tarjetas de moto (moto-card)
        List<WebElement> cards = driver.findElements(By.className("moto-card"));
        assertFalse(cards.isEmpty(), "Debe haber tarjetas con className 'moto-card'");
        assertTrue(cards.get(0).isDisplayed(), "La primera tarjeta debe ser visible");

        // By.className: badge de marca dentro del catalogo (getText)
        WebElement badgeMarca = driver.findElement(By.className("badge-marca"));
        String badgeText = badgeMarca.getText();
        assertTrue(badgeText.toUpperCase().contains("BAJAJ"), "El badge debe mostrar la marca: " + badgeText);

        // By.tagName: imagenes de la pagina (getAttribute)
        List<WebElement> imagenes = driver.findElements(By.tagName("img"));
        assertTrue(imagenes.size() > 1, "Debe haber imagenes en la pagina");
        String alt = imagenes.get(1).getAttribute("alt");
        assertNotNull(alt);

        ScreenshotHelper.takeScreenshot(driver, "s09-home-localizadores");
    }

    @Test
    @Order(2)
    @DisplayName("By.linkText para navegar a Contacto, Cotizar y Admin")
    void byLinkTextNavegacionMenu() {
        driver.get(baseUrl + "/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("heroKicker")));

        // By.linkText: enlace exacto "Contacto" del navbar
        WebElement linkContacto = driver.findElement(By.linkText("Contacto"));
        assertTrue(linkContacto.isDisplayed());
        assertTrue(linkContacto.getAttribute("href").contains("/contacto"));
        clickSafe(linkContacto);

        // Verificar navegacion a /contacto
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("contactoForm")));
        assertTrue(driver.getCurrentUrl().contains("/contacto"));
        WebElement h1Contacto = driver.findElement(By.tagName("h1"));
        assertTrue(h1Contacto.getText().contains("Cont")); // "Contáctanos"

        // By.linkText: enlace exacto "Cotizar" del navbar
        WebElement linkCotizar = driver.findElement(By.linkText("Cotizar"));
        assertTrue(linkCotizar.isDisplayed());
        clickSafe(linkCotizar);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cotizacionForm")));
        assertTrue(driver.getCurrentUrl().contains("/cotizar"));
        WebElement h1Cotizar = driver.findElement(By.tagName("h1"));
        assertTrue(h1Cotizar.getText().toLowerCase().contains("cotiza"));

        // By.linkText: enlace exacto "Admin"
        WebElement linkAdmin = driver.findElement(By.linkText("Admin"));
        assertTrue(linkAdmin.isEnabled());
        clickSafe(linkAdmin);
        wait.until(ExpectedConditions.urlContains("/admin"));
        assertTrue(driver.getCurrentUrl().contains("/admin"));

        ScreenshotHelper.takeScreenshot(driver, "s09-linktext-admin");
    }

    @Test
    @Order(3)
    @DisplayName("By.partialLinkText en ficha tecnica y operaciones en detalle")
    void byPartialLinkTextYOperacionesDetalle() {
        driver.get(baseUrl + "/moto/1");

        WebElement titulo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("detalleTitulo")));
        assertTrue(titulo.isDisplayed());
        assertFalse(titulo.getText().isBlank(), "El titulo del detalle no debe estar vacio");

        // By.partialLinkText: enlace "Ver ficha tecnica" (texto parcial: "ficha")
        WebElement linkFicha = driver.findElement(By.partialLinkText("ficha"));
        assertTrue(linkFicha.isDisplayed(), "El enlace parcial 'ficha' debe ser visible");
        assertTrue(linkFicha.getText().toLowerCase().contains("ficha"));
        assertTrue(linkFicha.getAttribute("href").contains("#detalleSpecs"));
        clickSafe(linkFicha); // click sobre enlace parcial

        // By.id: select de color (seleccion de opcion + isSelected)
        WebElement selectColor = driver.findElement(By.id("selectColor"));
        WebElement opcionRojo = selectColor.findElement(By.cssSelector("option[value='Rojo']"));
        opcionRojo.click();
        assertTrue(opcionRojo.isSelected(), "La opcion Rojo debe quedar seleccionada");
        assertEquals("Rojo", selectColor.getAttribute("value"));

        // By.id: boton agregar a cotizacion (isEnabled, isDisplayed, click)
        WebElement btnAgregar = driver.findElement(By.id("btnAgregarCotizacion"));
        assertTrue(btnAgregar.isEnabled(), "El boton agregar debe estar habilitado si hay stock");
        assertTrue(btnAgregar.isDisplayed(), "El boton agregar debe ser visible");
        clickSafe(btnAgregar); // operacion click

        // Verificar toast/mensaje visible (resultado de la operacion click)
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#toastContainer .alert")));
        assertTrue(toast.getText().toLowerCase().contains("agregada") || toast.getText().toLowerCase().contains("cotizaci"),
                "El toast debe confirmar la accion: " + toast.getText());

        ScreenshotHelper.takeScreenshot(driver, "s09-detalle-partiallink");
    }

    @Test
    @Order(4)
    @DisplayName("By.name + operaciones de formulario en /cotizar")
    void byNameYOperacionesFormularioCotizar() {
        // preparar carrito (necesario para poder enviar)
        driver.get(baseUrl + "/moto/1");
        WebElement btnAgregar = wait.until(ExpectedConditions.elementToBeClickable(By.id("btnAgregarCotizacion")));
        clickSafe(btnAgregar);
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#toastContainer .alert")));
        assertTrue(toast.isDisplayed());

        driver.get(baseUrl + "/cotizar");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cotizacionForm")));

        // By.name: tipoDocumento (radio) - isSelected + click
        WebElement radioDni = driver.findElement(By.name("tipoDocumento")); // primer match = DNI
        assertEquals("DNI", radioDni.getAttribute("value"));
        if (!radioDni.isSelected()) {
            clickSafe(radioDni);
        }
        assertTrue(radioDni.isSelected(), "El radio DNI debe estar seleccionado");

        // By.name: numeroDocumento (sendKeys, clear, getAttribute)
        WebElement numeroDoc = driver.findElement(By.name("numeroDocumento"));
        numeroDoc.sendKeys("12345678");
        assertEquals("12345678", numeroDoc.getAttribute("value"));
        numeroDoc.clear();
        assertEquals("", numeroDoc.getAttribute("value"));
        numeroDoc.sendKeys("87654321");
        assertEquals("87654321", numeroDoc.getAttribute("value"));

        // By.name: nombreCliente
        WebElement nombre = driver.findElement(By.name("nombreCliente"));
        nombre.sendKeys("Ana Maria Lopez");
        assertEquals("Ana Maria Lopez", nombre.getAttribute("value"));

        // By.name: telefonoCliente
        WebElement telefono = driver.findElement(By.name("telefonoCliente"));
        telefono.sendKeys("987654321");
        assertTrue(telefono.isDisplayed());

        // By.name: correoCliente
        WebElement correo = driver.findElement(By.name("correoCliente"));
        correo.sendKeys("ana.lopez@mail.com");
        assertTrue(correo.getAttribute("value").contains("@"));

        // By.name: distritoCliente (select)
        WebElement distrito = driver.findElement(By.name("distritoCliente"));
        distrito.findElement(By.cssSelector("option[value='Juliaca']")).click();
        assertEquals("Juliaca", distrito.getAttribute("value"));

        // By.name: formaPago - seleccionar Financiamiento y luego Contado (isSelected)
        List<WebElement> radiosPago = driver.findElements(By.name("formaPago"));
        assertEquals(2, radiosPago.size(), "Debe haber 2 opciones de forma de pago");
        WebElement contado = radiosPago.get(0);
        WebElement financiamiento = radiosPago.get(1);
        clickSafe(financiamiento);
        assertTrue(financiamiento.isSelected());
        assertFalse(contado.isSelected());
        clickSafe(contado);
        assertTrue(contado.isSelected());

        // By.name: aceptaTerminos (checkbox) - isSelected
        WebElement terminos = driver.findElement(By.name("aceptaTerminos"));
        assertFalse(terminos.isSelected(), "Inicialmente no debe estar marcado");
        clickSafe(terminos);
        assertTrue(terminos.isSelected(), "Debe quedar marcado tras click");

        // getText sobre etiqueta del formulario (By.className)
        WebElement tituloForm = driver.findElement(By.className("card-panel-title"));
        assertTrue(tituloForm.getText().toLowerCase().contains("cotizaci"));

        ScreenshotHelper.takeScreenshot(driver, "s09-cotizar-byname");
    }

    @Test
    @Order(5)
    @DisplayName("By.name + By.tagName en formulario de contacto")
    void byNameYTagNameEnContacto() {
        driver.get(baseUrl + "/contacto");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("contactoForm")));

        // By.tagName: h1
        WebElement h1 = driver.findElement(By.tagName("h1"));
        assertTrue(h1.getText().contains("Cont"));

        // By.name: campos del formulario de contacto
        WebElement nombre = driver.findElement(By.name("nombre"));
        nombre.sendKeys("Carlos Quispe");
        assertEquals("Carlos Quispe", nombre.getAttribute("value"));

        WebElement telefono = driver.findElement(By.name("telefono"));
        telefono.sendKeys("951222333");
        assertEquals("951222333", telefono.getAttribute("value"));

        WebElement correo = driver.findElement(By.name("correo"));
        correo.clear();
        correo.sendKeys("carlos.quispe@mail.com");
        assertTrue(correo.isDisplayed());
        assertTrue(correo.isEnabled());

        WebElement mensaje = driver.findElement(By.name("mensaje"));
        mensaje.sendKeys("Quisiera informacion sobre la Pulsar NS160 para uso urbano.");
        assertTrue(mensaje.getAttribute("value").contains("Pulsar"));

        // By.tagName: botones (verificar que existe el boton de enviar)
        List<WebElement> buttons = driver.findElements(By.tagName("button"));
        assertTrue(buttons.stream().anyMatch(b -> {
            String txt = b.getText();
            return txt != null && txt.toLowerCase().contains("enviar");
        }), "Debe existir un boton de enviar");

        // By.className: etiquetas del formulario (getText)
        List<WebElement> labels = driver.findElements(By.className("form-label"));
        assertTrue(labels.size() >= 4, "Debe haber etiquetas de formulario");

        ScreenshotHelper.takeScreenshot(driver, "s09-contacto-byname");
    }
}
