package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;
import pe.edu.iesptecnojuliaca.biblio.repository.LibroRepository;
import pe.edu.iesptecnojuliaca.biblio.service.LibroService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class JunitArrangeActAssertTest {

    private LibroService libroService;

    @BeforeEach
    void setUp() {
        // Arrange comun para todas las pruebas de la clase
        LibroRepository libroRepository = new LibroRepository();
        libroService = new LibroService(libroRepository);
    }

    @Test
    @DisplayName("listarLibros devuelve el catalogo completo con tres libros")
    void listarLibrosDevuelveCatalogoCompleto() {
        // Act
        List<Libro> libros = libroService.listarLibros();

        // Assert
        assertAll(
                () -> assertEquals(3, libros.size()),
                () -> assertEquals("Java desde cero", libros.get(0).getTitulo()),
                () -> assertEquals("Testing de Software", libros.get(2).getTitulo())
        );
    }

    @Test
    @DisplayName("obtenerLibro devuelve el libro correspondiente al ID 2")
    void obtenerLibroPorIdExistente() {
        // Act
        Libro libro = libroService.obtenerLibro(2);

        // Assert
        assertNotNull(libro);
        assertEquals("Spring Boot basico", libro.getTitulo());
        assertEquals("Ana Torres", libro.getAutor());
        assertEquals(2025, libro.getAnio());
    }

    @Test
    @DisplayName("obtenerLibro devuelve null cuando el ID esta fuera de rango")
    void obtenerLibroPorIdInexistente() {
        // Act
        Libro libro = libroService.obtenerLibro(99);

        // Assert
        assertNull(libro);
    }
}