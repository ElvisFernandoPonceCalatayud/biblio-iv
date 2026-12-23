package pe.edu.iesptecnojuliaca.biblio.unit;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.iesptecnojuliaca.biblio.dto.CotizacionRequest;
import pe.edu.iesptecnojuliaca.biblio.dto.DetalleRequest;
import pe.edu.iesptecnojuliaca.biblio.exception.BadRequestException;
import pe.edu.iesptecnojuliaca.biblio.exception.ResourceNotFoundException;
import pe.edu.iesptecnojuliaca.biblio.model.Cotizacion;
import pe.edu.iesptecnojuliaca.biblio.model.Moto;
import pe.edu.iesptecnojuliaca.biblio.repository.CotizacionRepository;
import pe.edu.iesptecnojuliaca.biblio.repository.MotoRepository;
import pe.edu.iesptecnojuliaca.biblio.service.CotizacionService;
import pe.edu.iesptecnojuliaca.biblio.service.ValidacionClienteService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CotizacionService - cálculo y reglas de cotización")
class CotizacionServiceUnitTest {

    @Mock
    private CotizacionRepository cotizacionRepository;
    @Mock
    private MotoRepository motoRepository;
    @Mock
    private ValidacionClienteService validacionClienteService;

    @InjectMocks
    private CotizacionService cotizacionService;

    @BeforeEach
    void setUp() {
        // Arrange (común): MockitoExtension inyecta los mocks
    }

    @AfterEach
    void tearDown() {
        // Limpieza (si aplica)
    }

    private Moto moto(Long id, String marca, String modelo, String precio, int stock) {
        Moto m = new Moto();
        m.setId(id);
        m.setMarca(marca);
        m.setModelo(modelo);
        m.setPrecioSoles(new BigDecimal(precio));
        m.setStock(stock);
        m.setCodigo("COD-" + id);
        return m;
    }

    private CotizacionRequest requestValida(List<DetalleRequest> detalles) {
        CotizacionRequest req = new CotizacionRequest();
        req.setTipoDocumento("DNI");
        req.setNumeroDocumento("12345678");
        req.setNombreCliente("Juan Perez");
        req.setTelefono("951000000");
        req.setCorreo("juan@correo.com");
        req.setDistrito("Juliaca");
        req.setFormaPago("Contado");
        req.setAceptaTerminos(true);
        req.setDetalles(detalles);
        return req;
    }

    private DetalleRequest det(Long motoId, int cantidad) {
        DetalleRequest d = new DetalleRequest();
        d.setMotoId(motoId);
        d.setCantidad(cantidad);
        return d;
    }

    @Nested
    @DisplayName("Cálculo de IGV y total")
    class CalculoImpuestos {

        @Test
        @DisplayName("debe calcular IGV 18% sobre subtotal")
        void debeCalcularIgv18Porciento() {
            // Arrange
            BigDecimal subtotal = new BigDecimal("14990.00");

            // Act
            BigDecimal igv = cotizacionService.calcularIgv(subtotal);

            // Assert
            assertEquals(new BigDecimal("2698.20"), igv);
        }

        @Test
        @DisplayName("debe calcular total como subtotal + IGV")
        void debeCalcularTotal() {
            // Arrange
            BigDecimal subtotal = new BigDecimal("14990.00");
            BigDecimal igv = new BigDecimal("2698.20");

            // Act
            BigDecimal total = cotizacionService.calcularTotal(subtotal, igv);

            // Assert
            assertEquals(new BigDecimal("17688.20"), total);
        }

        @ParameterizedTest(name = "subtotal={0} => igv={1}, total={2}")
        @CsvSource({
                "1000.00,180.00,1180.00",
                "5990.00,1078.20,7068.20",
                "0.00,0.00,0.00",
                "16490.00,2968.20,19458.20"
        })
        @DisplayName("debe calcular IGV y total para múltiples subtotales (parametrizado)")
        void debeCalcularIgvYTotalParametrizado(String subtotal, String igvEsperado, String totalEsperado) {
            // Arrange
            BigDecimal sub = new BigDecimal(subtotal);

            // Act
            BigDecimal igv = cotizacionService.calcularIgv(sub);
            BigDecimal total = cotizacionService.calcularTotal(sub, igv);

            // Assert
            assertEquals(new BigDecimal(igvEsperado), igv);
            assertEquals(new BigDecimal(totalEsperado), total);
        }
    }

    @Nested
    @DisplayName("Creación de cotización y stock")
    class CreacionYStock {

        @Test
        @DisplayName("debe calcular subtotal, IGV 18% y total exactos al crear cotización")
        void debeCalcularTotalesExactosAlCrear() {
            // Arrange
            Moto m = moto(4L, "Bajaj Pulsar", "NS200", "14990.00", 5);
            CotizacionRequest req = requestValida(List.of(det(4L, 2)));
            when(motoRepository.findById(4L)).thenReturn(Optional.of(m));
            when(motoRepository.save(any(Moto.class))).thenAnswer(inv -> inv.getArgument(0));
            when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(inv -> {
                Cotizacion c = inv.getArgument(0);
                c.setId(1L);
                return c;
            });
            when(validacionClienteService.normalizarFormaPago("Contado")).thenReturn("Contado");

            // Act
            Cotizacion creada = cotizacionService.crear(req);

            // Assert
            assertEquals(new BigDecimal("29980.00"), creada.getSubtotal());
            assertEquals(new BigDecimal("5396.40"), creada.getIgv());
            assertEquals(new BigDecimal("35376.40"), creada.getTotal());
            verify(cotizacionRepository).save(any(Cotizacion.class));
        }

        @Test
        @DisplayName("debe descontar stock cuando la cotización es válida")
        void debeDescontarStockCuandoEsValida() {
            // Arrange
            Moto m = moto(1L, "Bajaj Pulsar", "NS125", "7990.00", 5);
            CotizacionRequest req = requestValida(List.of(det(1L, 2)));
            when(motoRepository.findById(1L)).thenReturn(Optional.of(m));
            when(motoRepository.save(any(Moto.class))).thenAnswer(inv -> inv.getArgument(0));
            when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(inv -> inv.getArgument(0));
            when(validacionClienteService.normalizarFormaPago("Contado")).thenReturn("Contado");

            // Act
            cotizacionService.crear(req);

            // Assert
            ArgumentCaptor<Moto> motoCaptor = ArgumentCaptor.forClass(Moto.class);
            verify(motoRepository).save(motoCaptor.capture());
            assertEquals(3, motoCaptor.getValue().getStock());
            verify(cotizacionRepository).save(any(Cotizacion.class));
        }

        @Test
        @DisplayName("debe lanzar BadRequestException cuando el stock es insuficiente")
        void debeRechazarCuandoStockInsuficiente() {
            // Arrange
            Moto m = moto(2L, "Polux", "Sport 200", "8990.00", 2);
            CotizacionRequest req = requestValida(List.of(det(2L, 3)));
            when(motoRepository.findById(2L)).thenReturn(Optional.of(m));

            // Act + Assert
            BadRequestException ex = assertThrows(BadRequestException.class, () -> cotizacionService.crear(req));
            assertTrue(ex.getMessage().toLowerCase().contains("stock insuficiente"));
            verify(motoRepository, never()).save(any(Moto.class));
            verify(cotizacionRepository, never()).save(any(Cotizacion.class));
        }

        @Test
        @DisplayName("debe lanzar ResourceNotFoundException cuando la moto no existe")
        void debeLanzarNotFoundCuandoMotoNoExiste() {
            // Arrange
            CotizacionRequest req = requestValida(List.of(det(999L, 1)));
            when(motoRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(ResourceNotFoundException.class, () -> cotizacionService.crear(req));
            verify(cotizacionRepository, never()).save(any(Cotizacion.class));
        }
    }

    @Nested
    @DisplayName("Validación de solicitud de cotización")
    class ValidacionRequest {

        @Test
        @DisplayName("debe rechazar request nula")
        void debeRechazarRequestNula() {
            // Arrange
            CotizacionRequest req = null;

            // Act + Assert
            assertThrows(BadRequestException.class, () -> cotizacionService.validarRequest(req));
            verifyNoInteractions(validacionClienteService);
        }

        @Test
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
            BadRequestException ex = assertThrows(BadRequestException.class, () -> cotizacionService.validarRequest(req));
            assertTrue(ex.getMessage().toLowerCase().contains("detalle"));
        }

        @Test
        @DisplayName("debe rechazar detalle con cantidad menor a 1")
        void debeRechazarCantidadInvalida() {
            // Arrange
            CotizacionRequest req = requestValida(List.of(det(1L, 0)));

            // Act + Assert
            assertThrows(BadRequestException.class, () -> cotizacionService.validarRequest(req));
        }

        @Test
        @DisplayName("debe delegar validaciones de cliente al validador")
        void debeDelegarValidacionesAlValidador() {
            // Arrange
            CotizacionRequest req = requestValida(List.of(det(1L, 1)));

            // Act
            cotizacionService.validarRequest(req);

            // Assert
            verify(validacionClienteService).validarTipoDocumento("DNI");
            verify(validacionClienteService).validarNumeroDocumento("DNI", "12345678");
            verify(validacionClienteService).validarTelefono("951000000");
            verify(validacionClienteService).validarCorreo("juan@correo.com");
            verify(validacionClienteService).validarFormaPago("Contado");
            verify(validacionClienteService).validarAceptaTerminos(true);
        }
    }
}
