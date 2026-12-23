package pe.edu.iesptecnojuliaca.biblio.unit;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pe.edu.iesptecnojuliaca.biblio.dto.CotizacionRequest;
import pe.edu.iesptecnojuliaca.biblio.dto.DetalleRequest;
import pe.edu.iesptecnojuliaca.biblio.service.CotizacionService;
import pe.edu.iesptecnojuliaca.biblio.service.ValidacionClienteService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CotizacionService - cálculo y reglas de cotización (Semana 03)")
class CotizacionServiceUnitTest {

    private CotizacionService cotizacionService;
    private ValidacionClienteService validacionClienteService;

    @BeforeEach
    void setUp() {
        // Arrange (común): dependencias y servicio bajo prueba
        // En Semana 04 se aislará con Mockito: @Mock MotoRepository/CotizacionRepository.
        validacionClienteService = new ValidacionClienteService();
        cotizacionService = new CotizacionService(null, null, validacionClienteService);
    }

    @AfterEach
    void tearDown() {
        // Limpieza de estado compartido (si aplica)
        cotizacionService = null;
        validacionClienteService = null;
    }

    @Nested
    @DisplayName("Cálculo de IGV y total")
    class CalculoImpuestos {

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe calcular IGV 18% sobre subtotal")
        void debeCalcularIgv18Porciento() {
            // Arrange
            BigDecimal subtotal = new BigDecimal("14990.00");

            // Act
            // BigDecimal igv = cotizacionService.calcularIgv(subtotal);

            // Assert
            // assertEquals(new BigDecimal("2698.20"), igv);
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe calcular total como subtotal + IGV")
        void debeCalcularTotal() {
            // Arrange
            BigDecimal subtotal = new BigDecimal("14990.00");
            BigDecimal igv = new BigDecimal("2698.20");

            // Act
            // BigDecimal total = cotizacionService.calcularTotal(subtotal, igv);

            // Assert
            // assertEquals(new BigDecimal("17688.20"), total);
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "subtotal={0} => igv esperado={1}")
        @CsvSource({
                "1000.00,180.00",
                "5990.00,1078.20",
                "0.00,0.00"
        })
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe calcular IGV para múltiples subtotales (parametrizado)")
        void debeCalcularIgvParametrizado(String subtotal, String igvEsperado) {
            // Arrange
            // BigDecimal sub = new BigDecimal(subtotal);

            // Act
            // BigDecimal igv = cotizacionService.calcularIgv(sub);

            // Assert
            // assertEquals(new BigDecimal(igvEsperado), igv);
            assertNotNull(subtotal);
            assertNotNull(igvEsperado);
            fail("Pendiente Semana 04");
        }
    }

    @Nested
    @DisplayName("Validación de solicitud de cotización")
    class ValidacionRequest {

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar request nula")
        void debeRechazarRequestNula() {
            // Arrange
            CotizacionRequest req = null;

            // Act + Assert
            // assertThrows(BadRequestException.class, () -> cotizacionService.validarRequest(req));
            assertNull(req);
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar cotización sin detalles")
        void debeRechazarCotizacionSinDetalles() {
            // Arrange
            CotizacionRequest req = new CotizacionRequest();
            req.setTipoDocumento("DNI");
            req.setNumeroDocumento("12345678");
            req.setTelefono("951000000");
            req.setCorreo("a@b.com");
            req.setFormaPago("Contado");
            req.setAceptaTerminos(true);
            req.setDetalles(List.of());

            // Act + Assert
            // assertThrows(BadRequestException.class, () -> cotizacionService.validarRequest(req));
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar detalle con cantidad menor a 1")
        void debeRechazarCantidadInvalida() {
            // Arrange
            DetalleRequest det = new DetalleRequest();
            det.setMotoId(1L);
            det.setCantidad(0);

            // Act + Assert
            // validarRequest debe lanzar BadRequestException
            assertEquals(0, det.getCantidad());
            fail("Pendiente Semana 04");
        }
    }

    @Nested
    @DisplayName("Reglas de stock")
    class ReglasStock {

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar cotización cuando stock es insuficiente")
        void debeRechazarCuandoStockInsuficiente() {
            // Arrange
            // Mock motoRepository.findById -> moto con stock 2
            // Request con cantidad 3

            // Act + Assert
            // assertThrows(BadRequestException.class, () -> cotizacionService.crear(req));
            // verify(motoRepository, never()).save(any());
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe descontar stock cuando la cotización es válida")
        void debeDescontarStockCuandoEsValida() {
            // Arrange
            // Moto con stock 5, cantidad solicitada 2

            // Act
            // cotizacionService.crear(req)

            // Assert
            // verificar que stock quedó en 3 y se guardó cotización
            fail("Pendiente Semana 04");
        }
    }
}
