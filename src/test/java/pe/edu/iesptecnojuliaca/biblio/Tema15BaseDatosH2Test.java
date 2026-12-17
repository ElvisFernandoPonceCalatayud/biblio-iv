package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema15BaseDatosH2Test {

    private static final String URL = "jdbc:h2:mem:biblio_tema15;DB_CLOSE_DELAY=-1";
    private static final String USUARIO = "sa";
    private static final String CLAVE = "";

    private Connection conexion;

    @BeforeEach
    void setUp() throws SQLException {
        conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
        try (Statement st = conexion.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("CREATE TABLE libros (" +
                    "id INT PRIMARY KEY, " +
                    "titulo VARCHAR(120) NOT NULL, " +
                    "autor VARCHAR(100) NOT NULL, " +
                    "categoria VARCHAR(80), " +
                    "anio INT, " +
                    "stock INT NOT NULL DEFAULT 0)");
            st.execute("CREATE TABLE estudiantes (" +
                    "id INT PRIMARY KEY, " +
                    "nombre VARCHAR(100) NOT NULL, " +
                    "activo BOOLEAN NOT NULL DEFAULT TRUE)");
            st.execute("CREATE TABLE prestamos (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "id_estudiante INT NOT NULL, " +
                    "id_libro INT NOT NULL, " +
                    "fecha DATE DEFAULT CURRENT_DATE)");
            st.execute("INSERT INTO libros VALUES " +
                    "(1, 'Java desde cero', 'Carlos Perez', 'Programacion', 2026, 2), " +
                    "(2, 'Spring Boot basico', 'Ana Torres', 'Desarrollo Web', 2025, 1), " +
                    "(3, 'Testing de Software', 'Luis Ramos', 'Pruebas de Software', 2024, 0)");
            st.execute("INSERT INTO estudiantes VALUES (1, 'Ana Torres', TRUE), (2, 'Luis Ramos', FALSE)");
            st.execute("INSERT INTO prestamos (id_estudiante, id_libro) VALUES (1, 1)");
        }
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (conexion != null) {
            conexion.close();
        }
    }

    @Test
    @DisplayName("BD-01: la conexion H2 en memoria esta activa")
    void conexionH2Activa() throws SQLException {
        assertTrue(conexion.isValid(2));
        assertFalse(conexion.isClosed());
    }

    @Test
    @DisplayName("BD-02: el catalogo contiene tres libros registrados")
    void catalogoConTresLibros() throws SQLException {
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM libros")) {
            assertTrue(rs.next());
            assertEquals(3, rs.getInt("total"));
        }
    }

    @Test
    @DisplayName("BD-03: solo dos libros tienen stock disponible")
    void librosConStockDisponible() throws SQLException {
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT titulo FROM libros WHERE stock > 0 ORDER BY id")) {
            assertTrue(rs.next());
            assertEquals("Java desde cero", rs.getString("titulo"));
            assertTrue(rs.next());
            assertEquals("Spring Boot basico", rs.getString("titulo"));
            assertFalse(rs.next());
        }
    }

    @Test
    @DisplayName("BD-04: JOIN entre prestamos, estudiantes y libros")
    void consultaPrestamoActivoConJoin() throws SQLException {
        String sql = "SELECT e.nombre, l.titulo " +
                     "FROM prestamos p " +
                     "JOIN estudiantes e ON e.id = p.id_estudiante " +
                     "JOIN libros l ON l.id = p.id_libro " +
                     "WHERE e.activo = TRUE";
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            assertTrue(rs.next());
            assertEquals("Ana Torres", rs.getString("nombre"));
            assertEquals("Java desde cero", rs.getString("titulo"));
        }
    }

    @Test
    @DisplayName("BD-05: actualizar stock al registrar un prestamo")
    void actualizarStockAlPrestar() throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE libros SET stock = stock - 1 WHERE id = ? AND stock > 0")) {
            ps.setInt(1, 2);
            assertEquals(1, ps.executeUpdate());
        }
        try (PreparedStatement ps = conexion.prepareStatement(
                "SELECT stock FROM libros WHERE id = ?")) {
            ps.setInt(1, 2);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt("stock"));
            }
        }
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE libros SET stock = stock - 1 WHERE id = ? AND stock > 0")) {
            ps.setInt(1, 2);
            assertEquals(0, ps.executeUpdate(), "No debe actualizar un libro sin stock");
        }
    }

    @Test
    @DisplayName("BD-06: insertar un libro y consultarlo por ID")
    void insertarLibroYConsultarPorId() throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(
                "INSERT INTO libros (id, titulo, autor, categoria, anio, stock) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, 4);
            ps.setString(2, "Selenium WebDriver");
            ps.setString(3, "Elvis Ponce");
            ps.setString(4, "Automatizacion");
            ps.setInt(5, 2026);
            ps.setInt(6, 3);
            assertEquals(1, ps.executeUpdate());
        }
        try (PreparedStatement ps = conexion.prepareStatement(
                "SELECT titulo, stock FROM libros WHERE id = ?")) {
            ps.setInt(1, 4);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals("Selenium WebDriver", rs.getString("titulo"));
                assertEquals(3, rs.getInt("stock"));
            }
        }
    }
}