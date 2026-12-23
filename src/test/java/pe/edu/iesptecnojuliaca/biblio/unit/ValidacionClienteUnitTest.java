package pe.edu.iesptecnojuliaca.biblio.unit;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.iesptecnojuliaca.biblio.service.ValidacionClienteService;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ValidacionClienteService - validaciones de cliente/cotización (Semana 03)")
class ValidacionClienteUnitTest {

    private ValidacionClienteService validacionClienteService;

    @BeforeEach
    void setUp() {
        // Arrange (común): instancia limpia del validador
        validacionClienteService = new ValidacionClienteService();
    }

    @AfterEach
    void tearDown() {
        // Limpieza (si aplica)
        validacionClienteService = null;
    }

    @Nested
    @DisplayName("Documento DNI/RUC")
    class Documento {

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe aceptar DNI válido de 8 dígitos")
        void debeAceptarDniValido() {
            // Arrange
            String tipo = "DNI";
            String numero = "12345678";

            // Act + Assert
            // assertDoesNotThrow(() -> validacionClienteService.validarNumeroDocumento(tipo, numero));
            assertEquals(8, numero.length());
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "DNI inválido: [{0}]")
        @ValueSource(strings = {"1234567", "123456789", "ABCDEFGH", "", "12 34567"})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar DNI inválido (BVA/EP)")
        void debeRechazarDniInvalido(String dni) {
            // Arrange
            String tipo = "DNI";

            // Act + Assert
            // assertThrows(BadRequestException.class, () -> validacionClienteService.validarNumeroDocumento(tipo, dni));
            assertNotNull(dni);
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe aceptar RUC válido de 11 dígitos")
        void debeAceptarRucValido() {
            // Arrange
            String tipo = "RUC";
            String numero = "20123456789";

            // Act + Assert
            // assertDoesNotThrow(() -> validacionClienteService.validarNumeroDocumento(tipo, numero));
            assertEquals(11, numero.length());
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "RUC inválido: [{0}]")
        @ValueSource(strings = {"2012345678", "201234567890", "2012345678A", ""})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar RUC inválido (BVA/EP)")
        void debeRechazarRucInvalido(String ruc) {
            // Arrange
            String tipo = "RUC";

            // Act + Assert
            // assertThrows(BadRequestException.class, () -> validacionClienteService.validarNumeroDocumento(tipo, ruc));
            assertNotNull(ruc);
            fail("Pendiente Semana 04");
        }
    }

    @Nested
    @DisplayName("Teléfono y correo")
    class Contacto {

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe aceptar teléfono de 9 dígitos")
        void debeAceptarTelefonoValido() {
            // Arrange
            String telefono = "951000000";

            // Act + Assert
            // assertDoesNotThrow(() -> validacionClienteService.validarTelefono(telefono));
            assertEquals(9, telefono.length());
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "teléfono inválido: [{0}]")
        @ValueSource(strings = {"95100000", "9510000000", "95A000000", ""})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar teléfono inválido")
        void debeRechazarTelefonoInvalido(String telefono) {
            // Arrange / Act / Assert
            // assertThrows(BadRequestException.class, () -> validacionClienteService.validarTelefono(telefono));
            assertNotNull(telefono);
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "correo válido: {0}")
        @ValueSource(strings = {"cliente@correo.com", "ventas@henvidelsur.pe", "a.b_c@dominio.org"})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe aceptar correos válidos")
        void debeAceptarCorreoValido(String correo) {
            // Arrange / Act / Assert
            // assertDoesNotThrow(() -> validacionClienteService.validarCorreo(correo));
            assertNotNull(correo);
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "correo inválido: [{0}]")
        @ValueSource(strings = {"juan@correo", "juancorreo.com", "@correo.com", "", "juan @correo.com"})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar correos inválidos")
        void debeRechazarCorreoInvalido(String correo) {
            // Arrange / Act / Assert
            // assertThrows(BadRequestException.class, () -> validacionClienteService.validarCorreo(correo));
            assertNotNull(correo);
            fail("Pendiente Semana 04");
        }
    }

    @Nested
    @DisplayName("Forma de pago y términos")
    class FormaPagoYTerminos {

        @ParameterizedTest(name = "forma de pago válida: {0}")
        @CsvSource({"Contado,Contado", "Financiamiento,Financiamiento", "contado,Contado", "FINANCIAMIENTO,Financiamiento"})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe aceptar y normalizar forma de pago válida")
        void debeAceptarFormaPagoValida(String entrada, String esperado) {
            // Arrange
            // Act
            // String normalizado = validacionClienteService.normalizarFormaPago(entrada);

            // Assert
            // assertEquals(esperado, normalizado);
            assertNotNull(entrada);
            assertNotNull(esperado);
            fail("Pendiente Semana 04");
        }

        @ParameterizedTest(name = "forma de pago inválida: [{0}]")
        @ValueSource(strings = {"Credito", "Tarjeta", "", " "})
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar forma de pago inválida")
        void debeRechazarFormaPagoInvalida(String formaPago) {
            // Arrange / Act / Assert
            // assertThrows(BadRequestException.class, () -> validacionClienteService.validarFormaPago(formaPago));
            assertNotNull(formaPago);
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe rechazar cuando no acepta términos")
        void debeRechazarCuandoNoAceptaTerminos() {
            // Arrange
            Boolean acepta = false;

            // Act + Assert
            // assertThrows(BadRequestException.class, () -> validacionClienteService.validarAceptaTerminos(acepta));
            assertFalse(acepta);
            fail("Pendiente Semana 04");
        }

        @Test
        @Disabled("Implementación completa en Semana 04")
        @DisplayName("debe aceptar cuando acepta términos")
        void debeAceptarCuandoAceptaTerminos() {
            // Arrange
            Boolean acepta = true;

            // Act + Assert
            // assertDoesNotThrow(() -> validacionClienteService.validarAceptaTerminos(acepta));
            assertTrue(acepta);
            fail("Pendiente Semana 04");
        }
    }
}
