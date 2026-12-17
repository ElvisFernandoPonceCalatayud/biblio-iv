package pe.edu.iesptecnojuliaca.biblio.selenium.pom;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class SesionDetallePage extends BasePage {

    @FindBy(id = "modal-titulo")
    private WebElement tituloModal;

    @FindBy(id = "modal-temas")
    private WebElement listaTemas;

    @FindBy(id = "modal-cerrar")
    private WebElement botonCerrar;

    public SesionDetallePage(WebDriver driver) {
        super(driver);
    }

    public String titulo() {
        return esperarVisible(tituloModal).getText();
    }

    public String temas() {
        return esperarVisible(listaTemas).getText();
    }

    public void cerrar() {
        esperarClickeable(botonCerrar).click();
    }
}