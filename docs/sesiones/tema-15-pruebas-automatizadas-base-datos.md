# Tema 15 - Pruebas automatizadas con base de datos H2

**Objetivo:** verificar conectividad, insercion, consultas SQL y actualizaciones sobre una base de datos H2 en memoria.

## 1. Dependencia H2

La rama agrega H2 en alcance de pruebas al `pom.xml`:

```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <version>2.5.252</version>
    <scope>test</scope>
</dependency>
```

## 2. Esquema de pruebas

El script `src/test/resources/sql/tema15-biblio.sql` crea las tablas:

- `libros`: catalogo con stock.
- `estudiantes`: datos basicos y estado activo.
- `prestamos`: relacion entre estudiante y libro.

## 3. Casos de prueba de base de datos

| ID | Caso | Verificacion |
|---|---|---|
| BD-01 | Conexion H2 | `connection.isValid(2)` es true |
| BD-02 | Catalogo inicial | 3 libros registrados |
| BD-03 | Libros disponibles | Solo libros con stock > 0 |
| BD-04 | Prestamo activo con JOIN | Nombre del estudiante y titulo del libro |
| BD-05 | Actualizacion de stock | Stock disminuye al registrar prestamo |
| BD-06 | Insercion de libro | El nuevo libro se consulta por ID |

## 4. Ejecucion de la prueba

```powershell
.\mvnw.cmd test -Dtest=Tema15BaseDatosH2Test
```

La prueba usa `jdbc:h2:mem:biblio_tema15;DB_CLOSE_DELAY=-1`, por lo que no requiere instalar un motor externo.

## 5. Clase de prueba

Ver `src/test/java/pe/edu/iesptecnojuliaca/biblio/Tema15BaseDatosH2Test.java`.