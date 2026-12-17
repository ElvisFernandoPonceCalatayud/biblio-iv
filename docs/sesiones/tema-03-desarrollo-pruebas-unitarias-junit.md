# Tema 03 - Desarrollo de pruebas unitarias con JUnit 5

**Objetivo:** escribir pruebas unitarias claras y repetibles aplicando el patron Arrange-Act-Assert (AAA).

## 1. Patron AAA

| Fase | Proposito | Ejemplo en biblio-iv |
|---|---|---|
| Arrange | Preparar datos y dependencias | Crear `LibroRepository` y `LibroService` |
| Act | Ejecutar la unidad bajo prueba | `service.obtenerLibro(2)` |
| Assert | Verificar el resultado | `assertEquals("Spring Boot basico", ...)` |

## 2. Buenas practicas

- Un comportamiento verificable por prueba.
- Nombres descriptivos del escenario y resultado esperado.
- Uso de `@BeforeEach` para preparar el estado comun.
- Evitar dependencias entre pruebas.
- Preferir aserciones con mensaje cuando el diagnostico sea relevante.

## 3. Estructura de la suite

```text
src/test/java/pe/edu/iesptecnojuliaca/biblio/
  BiblioApplicationTests.java
  LibroServiceTest.java
  PrestamoServiceTest.java
  LibroAPITest.java
  CaminoBasicoPrestamoTest.java   (Tema 02)
  JunitArrangeActAssertTest.java  (Tema 03)
```

## 4. Ejecucion

```powershell
.\mvnw.cmd test
```