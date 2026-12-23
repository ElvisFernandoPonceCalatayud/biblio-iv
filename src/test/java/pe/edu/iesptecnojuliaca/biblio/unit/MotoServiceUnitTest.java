package pe.edu.iesptecnojuliaca.biblio.unit;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import pe.edu.iesptecnojuliaca.biblio.exception.BadRequestException;
import pe.edu.iesptecnojuliaca.biblio.exception.DuplicateCodigoException;
import pe.edu.iesptecnojuliaca.biblio.exception.ResourceNotFoundException;
import pe.edu.iesptecnojuliaca.biblio.model.Moto;
import pe.edu.iesptecnojuliaca.biblio.repository.MotoRepository;
import pe.edu.iesptecnojuliaca.biblio.service.MotoService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MotoService - reglas de negocio de motocicletas")
class MotoServiceUnitTest {

    @Mock
    private MotoRepository motoRepository;

    private MotoService motoService;

    @BeforeEach
    void setUp() {
        // Arrange (común)
        motoService = new MotoService(motoRepository);
    }

    @AfterEach
    void tearDown() {
        motoService = null;
    }

    private Moto motoBase() {
        Moto m = new Moto();
        m.setId(1L);
        m.setCodigo("BP-NS200");
        m.setMarca("Bajaj Pulsar");
        m.setModelo("NS200");
        m.setCategoria("Deportiva");
        m.setCilindrada(200);
        m.setPotencia("24.1 HP @ 9750 rpm");
        m.setPrecioSoles(new BigDecimal("14990.00"));
        m.setStock(4);
        m.setColor("Blanco Azul");
        m.setDescripcion("Moto deportiva");
        m.setRutaImagen("/img/moto-ns200.svg");
        return m;
    }

    @Nested
    @DisplayName("Validación de marca permitida")
    class MarcaPermitida {

        @Test
        @DisplayName("debe aceptar marca Bajaj Pulsar y normalizar")
        void debeAceptarMarcaBajajPulsar() {
            // Arrange
            Moto moto = motoBase();
            moto.setMarca(" bajaj pulsar ");
            when(motoRepository.existsByCodigo(anyString())).thenReturn(false);
            when(motoRepository.save(any(Moto.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            Moto creada = motoService.crear(moto);

            // Assert
            assertEquals("Bajaj Pulsar", creada.getMarca());
            verify(motoRepository).existsByCodigo("BP-NS200");
            verify(motoRepository).save(any(Moto.class));
        }

        @Test
        @DisplayName("debe aceptar marca Polux")
        void debeAceptarMarcaPolux() {
            // Arrange
            Moto moto = motoBase();
            moto.setCodigo("PX-SP200");
            moto.setMarca("polux");
            when(motoRepository.existsByCodigo("PX-SP200")).thenReturn(false);
            when(motoRepository.save(any(Moto.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            Moto creada = motoService.crear(moto);

            // Assert
            assertEquals("Polux", creada.getMarca());
            verify(motoRepository).save(any(Moto.class));
        }

        @ParameterizedTest(name = "marca inválida: {0}")
        @ValueSource(strings = {"Honda", "Yamaha", "Bajaj", ""})
        @DisplayName("debe rechazar marcas no permitidas")
        void debeRechazarMarcasNoPermitidas(String marca) {
            // Arrange
            Moto moto = motoBase();
            moto.setMarca(marca);

            // Act + Assert
            BadRequestException ex = assertThrows(BadRequestException.class, () -> motoService.crear(moto));
            assertTrue(ex.getMessage().contains("Bajaj Pulsar"));
            verify(motoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Normalización y validación de datos")
    class NormalizacionYValidacion {

        @Test
        @DisplayName("debe normalizar código a mayúsculas y sin espacios")
        void debeNormalizarCodigo() {
            // Arrange
            Moto moto = motoBase();
            moto.setCodigo(" bp-ns200 ");
            when(motoRepository.existsByCodigo("BP-NS200")).thenReturn(false);
            when(motoRepository.save(any(Moto.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            Moto creada = motoService.crear(moto);

            // Assert
            assertEquals("BP-NS200", creada.getCodigo());
            verify(motoRepository).existsByCodigo("BP-NS200");
        }

        @ParameterizedTest(name = "precio={0} -> inválido")
        @CsvSource({"-1", "-0.01", "-15000.00"})
        @DisplayName("debe rechazar precio negativo")
        void debeRechazarPrecioNegativo(String precio) {
            // Arrange
            Moto moto = motoBase();
            moto.setPrecioSoles(new BigDecimal(precio));

            // Act + Assert
            assertThrows(BadRequestException.class, () -> motoService.crear(moto));
            verify(motoRepository, never()).save(any());
        }

        @Test
        @DisplayName("debe rechazar stock negativo")
        void debeRechazarStockNegativo() {
            // Arrange
            Moto moto = motoBase();
            moto.setStock(-1);

            // Act + Assert
            assertThrows(BadRequestException.class, () -> motoService.crear(moto));
            verify(motoRepository, never()).save(any());
        }

        @Test
        @DisplayName("debe rechazar código duplicado al crear")
        void debeRechazarCodigoDuplicado() {
            // Arrange
            Moto moto = motoBase();
            when(motoRepository.existsByCodigo("BP-NS200")).thenReturn(true);

            // Act + Assert
            assertThrows(DuplicateCodigoException.class, () -> motoService.crear(moto));
            verify(motoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Búsqueda y filtros")
    class BusquedaYFiltros {

        @Test
        @DisplayName("debe rechazar rango de precio inválido (min > max)")
        void debeRechazarRangoPrecioInvalido() {
            // Arrange
            BigDecimal min = new BigDecimal("15000");
            BigDecimal max = new BigDecimal("5000");

            // Act + Assert
            BadRequestException ex = assertThrows(BadRequestException.class,
                    () -> motoService.listar(null, null, null, min, max, null));
            assertTrue(ex.getMessage().toLowerCase().contains("precio"));
            verify(motoRepository, never()).findAll(any(Specification.class), any(Sort.class));
        }
        @ParameterizedTest(name = "rango válido min={0} max={1}")
        @CsvSource({
                "0,5990",
                "5990,5990",
                "5990,20000",
                "10000,15000"
        })
        @DisplayName("debe aceptar rangos de precio válidos (límites incluidos)")
        void debeAceptarRangosDePrecioValidos(String min, String max) {
            // Arrange
            when(motoRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());

            // Act
            List<Moto> resultado = motoService.listar(null, null, null, new BigDecimal(min), new BigDecimal(max), null);

            // Assert
            assertNotNull(resultado);
            verify(motoRepository).findAll(any(Specification.class), any(Sort.class));
        }

        @Test
        @DisplayName("debe listar motos filtrando por marca y orden por defecto")
        void debeListarPorMarca() {
            // Arrange
            when(motoRepository.findAll(any(Specification.class), any(Sort.class)))
                    .thenReturn(List.of(motoBase()));

            // Act
            List<Moto> resultado = motoService.listar(null, "Bajaj Pulsar", null, null, null, null);

            // Assert
            assertEquals(1, resultado.size());
            ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
            verify(motoRepository).findAll(any(Specification.class), sortCaptor.capture());
            Sort sort = sortCaptor.getValue();
            assertEquals(Sort.Direction.ASC, sort.getOrderFor("marca").getDirection());
            assertEquals(Sort.Direction.ASC, sort.getOrderFor("modelo").getDirection());
        }

        @Test
        @DisplayName("debe listar motos filtrando por categoría y orden precioAsc")
        void debeListarPorCategoriaYOrden() {
            // Arrange
            when(motoRepository.findAll(any(Specification.class), any(Sort.class)))
                    .thenReturn(List.of(motoBase()));

            // Act
            List<Moto> resultado = motoService.listar(null, null, "Deportiva", null, null, "precioAsc");

            // Assert
            assertEquals(1, resultado.size());
            ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
            verify(motoRepository).findAll(any(Specification.class), sortCaptor.capture());
            Sort.Order order = sortCaptor.getValue().getOrderFor("precioSoles");
            assertNotNull(order);
            assertEquals(Sort.Direction.ASC, order.getDirection());
        }

        @Test
        @DisplayName("debe aplicar ordenamiento por cilindrada descendente")
        void debeOrdenarPorCilindradaDesc() {
            // Arrange
            when(motoRepository.findAll(any(Specification.class), any(Sort.class)))
                    .thenReturn(List.of());

            // Act
            motoService.listar(null, "Polux", "Urbana", new BigDecimal("5000"), new BigDecimal("20000"), "cilindradaDesc");

            // Assert
            ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
            verify(motoRepository).findAll(any(Specification.class), sortCaptor.capture());
            Sort.Order order = sortCaptor.getValue().getOrderFor("cilindrada");
            assertNotNull(order);
            assertEquals(Sort.Direction.DESC, order.getDirection());
        }
    }

    @Nested
    @DisplayName("Obtención y existencia")
    class Obtencion {

        @Test
        @DisplayName("debe lanzar ResourceNotFoundException cuando la moto no existe")
        void debeLanzarNotFoundCuandoNoExiste() {
            // Arrange
            when(motoRepository.findById(99L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(ResourceNotFoundException.class, () -> motoService.obtener(99L));
            verify(motoRepository).findById(99L);
        }
    }
}
