package pe.edu.iesptecnojuliaca.biblio.testng;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;
import pe.edu.iesptecnojuliaca.biblio.service.PrestamoService;

import java.util.ArrayList;
import java.util.List;

public class Tema14CicloVidaTestNGTest {

    private PrestamoService prestamoService;
    private List<String> bitacora;

    @BeforeClass(alwaysRun = true)
    public void antesDeLaClase() {
        prestamoService = new PrestamoService(new EstudianteRepository());
        bitacora = new ArrayList<>();
        bitacora.add("BeforeClass");
    }

    @BeforeMethod(alwaysRun = true)
    public void antesDeCadaPrueba() {
        bitacora.add("BeforeMethod");
    }

    @DataProvider(name = "escenariosPrestamo")
    public Object[][] escenariosPrestamo() {
        return new Object[][] {
                { "Sin stock", 0, true, 0, false },
                { "Lector inactivo", 2, false, 0, false },
                { "Limite alcanzado", 2, true, 3, false },
                { "Prestamo valido", 1, true, 2, true }
        };
    }

    @Test(dataProvider = "escenariosPrestamo", groups = { "prestamos", "regresion" })
    public void evaluarPrestamoSegunEscenario(String escenario, int stock,
                                               boolean activo, int prestamosActivos,
                                               boolean esperado) {
        boolean resultado = prestamoService.puedePrestar(stock, activo, prestamosActivos);
        Assert.assertEquals(resultado, esperado,
                "Escenario fallido: " + escenario);
    }

    @Test(groups = { "catalogo" }, dependsOnMethods = { "evaluarPrestamoSegunEscenario" })
    public void catalogoDisponible() {
        Assert.assertEquals(prestamoService.puedePrestar(1, true, 0), true);
    }

    @AfterMethod(alwaysRun = true)
    public void despuesDeCadaPrueba() {
        bitacora.add("AfterMethod");
    }

    @AfterClass(alwaysRun = true)
    public void despuesDeLaClase() {
        Assert.assertTrue(bitacora.contains("BeforeClass"));
        Assert.assertTrue(bitacora.contains("BeforeMethod"));
        Assert.assertTrue(bitacora.contains("AfterMethod"));
    }
}