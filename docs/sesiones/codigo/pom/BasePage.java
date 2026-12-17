package pe.edu.iesptecnojuliaca.biblio.selenium.pom;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    protected WebElement esperarVisible(WebElement elemento) {
        return wait.until(ExpectedConditions.visibilityOf(elemento));
    }

    protected WebElement esperarClickeable(WebElement elemento) {
        return wait.until(ExpectedConditions.elementToBeClickable(elemento));
    }
}