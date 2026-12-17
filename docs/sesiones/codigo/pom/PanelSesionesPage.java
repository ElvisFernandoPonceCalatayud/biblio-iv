package pe.edu.iesptecnojuliaca.biblio.selenium.pom;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class PanelSesionesPage extends BasePage {

    @FindBy(id = "titulo-sesiones")
    private WebElement tituloSeccion;

    @FindBy(id = "buscar")
    private WebElement campoBusqueda;

    @FindBy(css = "#grid-sesiones .tarjeta")
    private List<WebElement> tarjetas;

    @FindBy(id = "metrica-leidas")
    private WebElement metricaLeidas;

    public PanelSesionesPage(WebDriver driver) {
        super(driver);
    }

    public String tituloSeccion() {
        return esperarVisible(tituloSeccion).getText();
    }

    public PanelSesionesPage buscar(String texto) {
        WebElement campo = esperarVisible(campoBusqueda);
        campo.clear();
        campo.sendKeys(texto);
        return this;
    }

    public int cantidadTarjetas() {
        return tarjetas.size();
    }

    public SesionDetallePage abrirSesion(int numero) {
        for (WebElement tarjeta : tarjetas) {
            if (String.valueOf(numero).equals(tarjeta.getDomAttribute("data-numero"))) {
                esperarClickeable(tarjeta).click();
                return new SesionDetallePage(driver);
            }
        }
        throw new IllegalStateException("No se encontro la tarjeta de la sesion " + numero);
    }

    public String metricaLeidas() {
        return esperarVisible(metricaLeidas).getText();
    }
}