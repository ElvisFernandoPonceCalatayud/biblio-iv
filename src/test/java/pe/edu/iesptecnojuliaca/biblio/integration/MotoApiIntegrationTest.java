package pe.edu.iesptecnojuliaca.biblio.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Integración API /api/motos")
class MotoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String nuevaMotoJson(String codigo, String marca) {
        return """
                {
                  "codigo": "%s",
                  "marca": "%s",
                  "modelo": "Modelo Test",
                  "categoria": "Urbana",
                  "cilindrada": 150,
                  "potencia": "12 HP @ 8000 rpm",
                  "precioSoles": 6500.00,
                  "stock": 5,
                  "color": "Negro",
                  "descripcion": "Moto de prueba integracion",
                  "rutaImagen": "/img/moto-str150.svg"
                }
                """.formatted(codigo, marca);
    }

    @Test
    @DisplayName("GET /api/motos debe listar motos (200)")
    void debeListarMotos() throws Exception {
        mockMvc.perform(get("/api/motos"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0].marca", anyOf(is("Bajaj Pulsar"), is("Polux"))));
    }

    @Test
    @DisplayName("GET /api/motos debe filtrar por marca y categoría (200)")
    void debeFiltrarPorMarcaYCategoria() throws Exception {
        mockMvc.perform(get("/api/motos")
                        .param("marca", "Bajaj Pulsar")
                        .param("categoria", "Deportiva"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[*].marca", everyItem(is("Bajaj Pulsar"))))
                .andExpect(jsonPath("$[*].categoria", everyItem(is("Deportiva"))));
    }

    @Test
    @DisplayName("GET /api/motos/{id} debe obtener moto existente (200)")
    void debeObtenerMotoExistente() throws Exception {
        mockMvc.perform(get("/api/motos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.codigo", is("BP-NS125")))
                .andExpect(jsonPath("$.marca", is("Bajaj Pulsar")));
    }

    @Test
    @DisplayName("GET /api/motos/{id} debe responder 404 cuando no existe")
    void debeResponder404CuandoNoExiste() throws Exception {
        mockMvc.perform(get("/api/motos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("no encontrada")))
                .andExpect(jsonPath("$.path", is("/api/motos/9999")));
    }

    @Test
    @DisplayName("POST /api/motos debe crear moto válida (201)")
    void debeCrearMotoValida() throws Exception {
        mockMvc.perform(post("/api/motos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevaMotoJson("PX-NEW01", "Polux")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.codigo", is("PX-NEW01")))
                .andExpect(jsonPath("$.marca", is("Polux")));
    }

    @Test
    @DisplayName("POST /api/motos debe rechazar moto inválida (400)")
    void debeRechazarMotoInvalida() throws Exception {
        String invalida = """
                {
                  "codigo": "",
                  "marca": "Polux",
                  "modelo": "",
                  "categoria": "",
                  "cilindrada": 10,
                  "potencia": "",
                  "precioSoles": -1,
                  "stock": -1,
                  "color": "",
                  "descripcion": "",
                  "rutaImagen": ""
                }
                """;
        mockMvc.perform(post("/api/motos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalida))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("POST /api/motos debe rechazar código duplicado (409)")
    void debeRechazarCodigoDuplicado() throws Exception {
        mockMvc.perform(post("/api/motos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevaMotoJson("BP-NS125", "Bajaj Pulsar")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("código")));
    }

    @Test
    @DisplayName("PUT /api/motos/{id} debe actualizar moto (200)")
    void debeActualizarMoto() throws Exception {
        String cambios = """
                {
                  "codigo": "BP-NS125",
                  "marca": "Bajaj Pulsar",
                  "modelo": "NS125",
                  "categoria": "Urbana",
                  "cilindrada": 125,
                  "potencia": "12 HP @ 8500 rpm",
                  "precioSoles": 8200.00,
                  "stock": 10,
                  "color": "Rojo",
                  "descripcion": "Actualizada en test",
                  "rutaImagen": "/img/moto-ns125.svg"
                }
                """;
        mockMvc.perform(put("/api/motos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cambios))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.precioSoles", is(8200.00)))
                .andExpect(jsonPath("$.stock", is(10)))
                .andExpect(jsonPath("$.color", is("Rojo")));
    }

    @Test
    @DisplayName("DELETE /api/motos/{id} debe eliminar y luego responder 404 al consultar")
    void debeEliminarYConfirmar404() throws Exception {
        // Arrange: crear moto para no afectar seed
        MvcResult created = mockMvc.perform(post("/api/motos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevaMotoJson("PX-DEL01", "Polux")))
                .andExpect(status().isCreated())
                .andReturn();
        String body = created.getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1");

        // Act: eliminar
        mockMvc.perform(delete("/api/motos/{id}", id))
                .andExpect(status().isNoContent());

        // Assert: ya no existe
        mockMvc.perform(get("/api/motos/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}
