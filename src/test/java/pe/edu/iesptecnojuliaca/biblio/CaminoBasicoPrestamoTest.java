package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;
import pe.edu.iesptecnojuliaca.biblio.service.PrestamoService;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaminoBasicoPrestamoTest {

    private PrestamoService prestamoService;

    @BeforeEach
    void setUp() {
        prestamoService = new PrestamoService(new EstudianteRepository());
    }

    @Test
    @DisplayName("CB-01: stock menor o igual a cero deniega el prestamo")
    void caminoBasico01StockSinDisponibilidad() {
        assertFalse(prestamoService.puedePrestar(0, true, 0));
        assertFalse(prestamoService.puedePrestar(-1, true, 0));
    }

    @Test
    @DisplayName("CB-02: lector inactivo deniega el prestamo aunque exista stock")
    void caminoBasico02LectorInactivo() {
        assertFalse(prestamoService.puedePrestar(2, false, 0));
    }

    @Test
    @DisplayName("CB-03: tres o mas prestamos activos deniegan el prestamo")
    void caminoBasico03LimiteDePrestamos() {
        assertFalse(prestamoService.puedePrestar(2, true, 3));
        assertFalse(prestamoService.puedePrestar(2, true, 4));
    }

    @Test
    @DisplayName("CB-04: condiciones validas autorizan el prestamo")
    void caminoBasico04PrestamoAutorizado() {
        assertTrue(prestamoService.puedePrestar(1, true, 0));
        assertTrue(prestamoService.puedePrestar(2, true, 2));
    }
}