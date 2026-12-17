-- Esquema y datos de prueba para Tema 15 - biblio-iv
DROP ALL OBJECTS;

CREATE TABLE libros (
    id INT PRIMARY KEY,
    titulo VARCHAR(120) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    categoria VARCHAR(80),
    anio INT,
    stock INT NOT NULL DEFAULT 0
);

CREATE TABLE estudiantes (
    id INT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE prestamos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_estudiante INT NOT NULL,
    id_libro INT NOT NULL,
    fecha DATE DEFAULT CURRENT_DATE,
    CONSTRAINT fk_prestamo_estudiante FOREIGN KEY (id_estudiante) REFERENCES estudiantes(id),
    CONSTRAINT fk_prestamo_libro FOREIGN KEY (id_libro) REFERENCES libros(id)
);

INSERT INTO libros (id, titulo, autor, categoria, anio, stock) VALUES
    (1, 'Java desde cero', 'Carlos Perez', 'Programacion', 2026, 2),
    (2, 'Spring Boot basico', 'Ana Torres', 'Desarrollo Web', 2025, 1),
    (3, 'Testing de Software', 'Luis Ramos', 'Pruebas de Software', 2024, 0);

INSERT INTO estudiantes (id, nombre, activo) VALUES
    (1, 'Ana Torres', TRUE),
    (2, 'Luis Ramos', FALSE);

INSERT INTO prestamos (id_estudiante, id_libro) VALUES (1, 1);