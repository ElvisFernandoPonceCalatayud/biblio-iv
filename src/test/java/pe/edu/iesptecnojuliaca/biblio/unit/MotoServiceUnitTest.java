package pe.edu.iesptecnojuliaca.biblio.unit;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.iesptecnojuliaca.biblio.service.MotoService;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MotoService - reglas de negocio de motocicletas (Semana 03)")
class MotoServiceUnitTest {

    private MotoService motoService;

    @BeforeEach
    void setUp() {
        // Arrange (común): inicializar servicio y datos base
        // Nota: en Semana 04 se usará Mockito para mockear MotoRepository.
        // motoService = new MotoService(motoRepositoryMock);
    }

    @AfterEach
    void tearDown() {
        // Limpieza de estado compartido (si aplica)
        motoService = null;
    }

    @Nested
    @DisplayName("Validación de marca permitida")
    class MarcaPermitida {

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe aceptar marca Bajaj Pulsar")
        void debeAceptarMarcaBajajPulsar() {
            // Arrange
            // Preparar una moto con marca "Bajaj Pulsar"

            // Act
            // Invocar la validación/creación

            // Assert
            // Verificar que no lanza excepción y normaliza la marca
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe aceptar marca Polux")
        void debeAceptarMarcaPolux() {
            // Arrange
            // Preparar una moto con marca "Polux"

            // Act
            // Invocar la validación/creación

            // Assert
            // Verificar que no lanza excepción
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "marca inválida: {0}")
        @ValueSource(strings = {"Honda", "Yamaha", "", "  "})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar marcas no permitidas")
        void debeRechazarMarcasNoPermitidas(String marca) {
            // Arrange
            // Preparar moto con marca no permitida

            // Act + Assert
            // Verificar BadRequestException con mensaje de marcas permitidas
            assertNotNull(marca);
            fail("Pendiente Semana 04");
        }
    }

    @Nested
    @DisplayName("Normalización y validación de datos")
    class NormalizacionYValidacion {

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe normalizar código a mayúsculas y sin espacios")
        void debeNormalizarCodigo() {
            // Arrange
            // Moto con codigo " bp-ns200 "

            // Act
            // Crear/normalizar

            // Assert
            // Esperar "BP-NS200"
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "precio={0} -> inválido")
        @CsvSource({"-1", "-0.01"})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar precio negativo")
        void debeRechazarPrecioNegativo(String precio) {
            // Arrange
            // Moto con precio negativo

            // Act + Assert
            // Verificar BadRequestException
            assertNotNull(precio);
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar stock negativo")
        void debeRechazarStockNegativo() {
            // Arrange
            // Moto con stock -1

            // Act + Assert
            // Verificar BadRequestException
            fail("Pendiente Semana 04");
        }
    }

    @Nested
    @DisplayName("Búsqueda y filtros")
    class BusquedaYFiltros {

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar rango de precio inválido (min > max)")
        void debeRechazarRangoPrecioInvalido() {
            // Arrange
            // minPrecio=15000, maxPrecio=5000

            // Act + Assert
            // Verificar BadRequestException
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe listar motos filtrando por marca")
        void debeListarPorMarca() {
            // Arrange
            // Mock repository devolviendo lista

            // Act
            // motoService.listar(null, "Bajaj Pulsar", null, null, null, null)

            // Assert
            // Verificar llamada al repositorio y resultado
            fail("Pendiente Semana 04");
        }
    }
}
