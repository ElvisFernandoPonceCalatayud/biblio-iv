package pe.edu.iesptecnojuliaca.biblio;
import okhttp3.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class LibroAPITest {

    @Test
    @Disabled("Prueba de integración manual: requiere servidor corriendo en localhost:8080")
    public void obtenerLibros() throws IOException { // CamelCase en lugar de snake_case

        // 1. Crear el cliente (No necesitas newBuilder().build() si no configuras nada)
        OkHttpClient client = new OkHttpClient();

        // 2. Petici��n GET correcta (OkHttp 5 NO permite body en un GET)
        Request request = new Request.Builder()
                .url("http://localhost:8080/libros")
                .get() // <-- Aqu�� estaba el error principal
                .build();
        try (Response response = client.newCall(request).execute()) {

            assertEquals(200, response.code(), "El c��digo de estado debe ser 200");
            assertNotNull(response.body(), "El cuerpo de la respuesta no debe ser nulo");
            String jsonResponse = response.body().string();
            assertFalse(jsonResponse.isEmpty(), "El JSON devuelto no debe estar vac��o");
            System.out.println("Test Exitoso. Respuesta del servidor:");
            System.out.println(jsonResponse);
        }
    }
}
