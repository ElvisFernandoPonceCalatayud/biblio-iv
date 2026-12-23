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
@DisplayName("Integración API /api/contacto")
class ContactoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /api/contacto debe registrar consulta válida (201)")
    void debeRegistrarConsultaValida() throws Exception {
        String req = """
                {
                  "nombre": "Ana Torres",
                  "correo": "ana@mail.com",
                  "telefono": "951222333",
                  "mensaje": "Deseo informacion de la Pulsar NS200"
                }
                """;

        mockMvc.perform(post("/api/contacto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(req))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.nombre", is("Ana Torres")))
                .andExpect(jsonPath("$.correo", is("ana@mail.com")));
    }

    @Test
    @DisplayName("POST /api/contacto debe rechazar campos vacíos/inválidos (400)")
    void debeRechazarCamposVacios() throws Exception {
        String req = """
                {
                  "nombre": "",
                  "correo": "invalido",
                  "telefono": "",
                  "mensaje": ""
                }
                """;

        mockMvc.perform(post("/api/contacto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(req))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors", aMapWithSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("GET /api/contacto debe listar consultas (200)")
    void debeListarConsultas() throws Exception {
        String req = """
                {
                  "nombre": "Carlos",
                  "correo": "carlos@mail.com",
                  "telefono": "999888777",
                  "mensaje": "Consulta de prueba"
                }
                """;
        mockMvc.perform(post("/api/contacto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(req))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/contacto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));
    }
}
