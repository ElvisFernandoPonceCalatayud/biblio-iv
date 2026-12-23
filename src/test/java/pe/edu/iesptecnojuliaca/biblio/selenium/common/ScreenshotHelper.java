package pe.edu.iesptecnojuliaca.biblio.selenium.common;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilidad para guardar capturas PNG en target/screenshots/.
 */
public final class ScreenshotHelper {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ScreenshotHelper() {
    }

    public static Path takeScreenshot(WebDriver driver, String nombreBase) {
        if (!(driver instanceof TakesScreenshot)) {
            throw new IllegalArgumentException("El driver no soporta capturas de pantalla");
        }
        Path dir = DriverConfig.screenshotsDir();
        String safeName = nombreBase == null ? "captura" : nombreBase.replaceAll("[^a-zA-Z0-9-_]", "_");
        String fileName = safeName + "_" + LocalDateTime.now().format(TS) + ".png";
        Path destino = dir.resolve(fileName);
        try {
            Path tmp = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(tmp, destino, StandardCopyOption.REPLACE_EXISTING);
            return destino;
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar la captura: " + destino, e);
        }
    }
}
