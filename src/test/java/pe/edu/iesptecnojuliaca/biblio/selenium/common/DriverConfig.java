package pe.edu.iesptecnojuliaca.biblio.selenium.common;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Configuración central de WebDriver para Selenium (Semana 08).
 * - Usa Selenium Manager (integrado en Selenium 4) para resolver el driver.
 * - Permite modo headless configurable por propiedad del sistema: -Dheadless=true|false
 * - Ventana 1366x768 y timeouts razonables.
 */
public final class DriverConfig {

    private static final String SCREENSHOTS_DIR = "target/screenshots";

    private DriverConfig() {
    }

    public static WebDriver createChromeDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1366,768");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");

        // Permite forzar binario si Chrome no está en PATH (instalaciones Windows comunes)
        String binary = resolveChromeBinary();
        if (binary != null) {
            options.setBinary(binary);
        }

        if (isHeadless()) {
            options.addArguments("--headless=new");
        }

        ChromeDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        return driver;
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }

    public static Path screenshotsDir() {
        Path dir = Path.of(SCREENSHOTS_DIR);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de capturas: " + dir, e);
        }
        return dir;
    }

    private static String resolveChromeBinary() {
        // Si el usuario define -Dchrome.binary, respetarlo
        String custom = System.getProperty("chrome.binary");
        if (custom != null && !custom.isBlank() && Files.exists(Path.of(custom))) {
            return custom;
        }
        String[] candidates = new String[] {
                "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
                "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
                System.getenv("LOCALAPPDATA") == null ? null
                        : System.getenv("LOCALAPPDATA") + "\\Google\\Chrome\\Application\\chrome.exe"
        };
        for (String c : candidates) {
            if (c != null && Files.exists(Path.of(c))) {
                return c;
            }
        }
        return null; // Selenium Manager / PATH se encargan
    }
}
