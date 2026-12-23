package pe.edu.iesptecnojuliaca.biblio.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Integración API /api/cotizaciones")
class CotizacionApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String requestValido(long motoId, int cantidad) {
        return """
                {
                  "tipoDocumento": "DNI",
                  "numeroDocumento": "12345678",
                  "nombreCliente": "Juan Perez",
                  "telefono": "951000000",
                  "correo": "juan@correo.com",
                  "distrito": "Juliaca",
                  "formaPago": "Contado",
                  "aceptaTerminos": true,
                  "detalles": [
                    { "motoId": %d, "cantidad": %d }
                  ]
                }
                """.formatted(motoId, cantidad);
    }

    @Test
    @DisplayName("POST /api/cotizaciones debe crear cotización (201), calcular IGV y descontar stock")
    void debeCrearCotizacionYDescontarStock() throws Exception {
        // Arrange: stock inicial de moto 4 (NS200, precio 14990.00, stock 4)
        mockMvc.perform(get("/api/motos/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(4)));

        // Act
        mockMvc.perform(post("/api/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido(4L, 1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.subtotal", is(14990.00)))
                .andExpect(jsonPath("$.igv", is(2698.20)))
                .andExpect(jsonPath("$.total", is(17688.20)))
                .andExpect(jsonPath("$.detalles", hasSize(1)));

        // Assert: stock descontado
        mockMvc.perform(get("/api/motos/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(3)));
    }

    @Test
    @DisplayName("POST /api/cotizaciones debe rechazar stock insuficiente (400)")
    void debeRechazarStockInsuficiente() throws Exception {
        // moto 5 (RS200) tiene stock 3 en seed
        mockMvc.perform(post("/api/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido(5L, 999)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Stock insuficiente")));
    }

    @Test
    @DisplayName("POST /api/cotizaciones debe rechazar DNI inválido (400)")
    void debeRechazarDniInvalido() throws Exception {
        String req = """
                {
                  "tipoDocumento": "DNI",
                  "numeroDocumento": "12345",
                  "nombreCliente": "Juan Perez",
                  "telefono": "951000000",
                  "correo": "juan@correo.com",
                  "distrito": "Juliaca",
                  "formaPago": "Contado",
                  "aceptaTerminos": true,
                  "detalles": [ { "motoId": 1, "cantidad": 1 } ]
                }
                """;
        mockMvc.perform(post("/api/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(req))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("POST /api/cotizaciones debe rechazar cantidad inválida (400)")
    void debeRechazarCantidadInvalida() throws Exception {
        String req = """
                {
                  "tipoDocumento": "DNI",
                  "numeroDocumento": "12345678",
                  "nombreCliente": "Juan Perez",
                  "telefono": "951000000",
                  "correo": "juan@correo.com",
                  "distrito": "Juliaca",
                  "formaPago": "Contado",
                  "aceptaTerminos": true,
                  "detalles": [ { "motoId": 1, "cantidad": 0 } ]
                }
                """;
        mockMvc.perform(post("/api/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(req))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("POST /api/cotizaciones debe rechazar moto inexistente (404)")
    void debeRechazarMotoInexistente() throws Exception {
        mockMvc.perform(post("/api/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestValido(9999L, 1)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}
