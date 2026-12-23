# Semana 03 — Estrategia de Pruebas Unitarias (JUnit 5)

**Proyecto:** Web catálogo y venta de motocicletas — Grupo Henvi del Sur E.I.R.L.  
**Rama:** `semana-03-diseno-unitarias-junit`  
**Stack de pruebas:** JUnit Jupiter 5.12.2 (ya configurado en `pom.xml`), Java 21, Spring Boot 4.0.8.

## 1. Objetivo
Definir la estrategia, convenciones y estructura base para las pruebas unitarias del proyecto, de modo que las implementaciones de la Semana 04 sean consistentes, aisladas y mantenibles.

## 2. Alcance unitario (Semana 03/04)
Servicios con lógica de negocio pura o fácilmente aislable:
- `MotoService`: validación de marca permitida (solo **Bajaj Pulsar** y **Polux**), normalización de código/marca, reglas de precio/stock, filtros.
- `CotizacionService`: cálculo de subtotal/IGV (18%)/total, validación de request, reglas de stock insuficiente.
- `ValidacionClienteService`: validación de DNI (8 dígitos), RUC (11 dígitos), teléfono (9 dígitos), correo, forma de pago (`Contado`/`Financiamiento`) y aceptación de términos.

> Regla de negocio crítica: no se permiten productos ni marcas fuera de Bajaj Pulsar y Polux.

## 3. Patrón AAA (Arrange – Act – Assert)

Todas las pruebas siguen AAA para legibilidad y diagnóstico rápido:

```java
@Test
@DisplayName("debe calcular IGV del 18% para subtotal válido")
void debeCalcularIgv() {
    // Arrange (Preparar): datos de entrada y dependencias
    BigDecimal subtotal = new BigDecimal("1000.00");

    // Act (Actuar): ejecutar UNA acción bajo prueba
    BigDecimal igv = cotizacionService.calcularIgv(subtotal);

    // Assert (Verificar): comprobar resultado esperado
    assertEquals(new BigDecimal("180.00"), igv);
}
```

**Reglas AAA:**
- Un solo bloque Act por prueba (una conducta bajo prueba).
- Asserts claros y específicos; evitar asserts irrelevantes.
- No lógica condicional compleja dentro del test.
- Datos de prueba mínimos pero representativos (casos positivos, negativos y frontera).

## 4. Convención de nombres

### Clases
- `*UnitTest.java` para pruebas unitarias (ej. `MotoServiceUnitTest`).
- Ubicación: `src/test/java/pe/edu/iesptecnojuliaca/biblio/unit/`.

### Métodos
Formato recomendado: `debe<Resultado>Cuando<Condicion>` / `noDebe<Resultado>Cuando<Condicion>`.

Ejemplos:
- `debeCalcularTotalCuandoSubtotalEsValido()`
- `noDebeCrearCotizacionCuandoStockEsInsuficiente()`
- `debeRechazarDniCuandoTiene7Digitos()`
- `debeAceptarMarcaCuandoEsBajajPulsar()`

### @DisplayName
- Clase: nombre del componente + contexto (`"MotoService - reglas de negocio"`).
- Método: frase legible en español que describa el comportamiento esperado.

## 5. Aislamiento con Mockito

Las pruebas unitarias **no** levantan el contexto de Spring (`@SpringBootTest` queda fuera). Se aíslan dependencias externas:

- **Mockito** para simular repositorios/colaboradores (`MotoRepository`, `CotizacionRepository`, `ValidacionClienteService` cuando corresponda).
- `@ExtendWith(MockitoExtension.class)` para inicializar mocks.
- `@Mock` para dependencias; `@InjectMocks` para la clase bajo prueba.
- `when(...).thenReturn(...)` para configurar comportamiento.
- `verify(...)` para confirmar interacciones relevantes (ej. que se descuenta stock y se guarda).

Ejemplo (referencial):
```java
@ExtendWith(MockitoExtension.class)
class CotizacionServiceUnitTest {
    @Mock private CotizacionRepository cotizacionRepository;
    @Mock private MotoRepository motoRepository;
    @Mock private ValidacionClienteService validacionClienteService;
    @InjectMocks private CotizacionService cotizacionService;
}
```

> Nota: si Mockito no está en el `pom.xml` al ejecutar la Semana 04, se agregará `mockito-junit-jupiter` (scope test). Los esqueletos de Semana 03 compilan con JUnit 5 y dejan la estructura lista.

## 6. Anotaciones JUnit 5 a usar

| Anotación | Uso en el proyecto |
|---|---|
| `@Test` | Caso de prueba unitario simple. |
| `@DisplayName` | Nombre legible del caso/clase. |
| `@BeforeEach` | Preparar datos comunes (DTOs, entidades, servicio bajo prueba). |
| `@AfterEach` | Limpiar estado compartido (si aplica). |
| `@Nested` | Agrupar casos por comportamiento (ej. "Cálculo IGV", "Validación DNI/RUC"). |
| `@ParameterizedTest` | Repetir la misma regla con múltiples entradas (BVA/EP). |
| `@CsvSource` / `@MethodSource` | Fuente de datos para parametrizadas. |
| `@Disabled` | Marcar esqueletos pendientes (se retira en Semana 04). |
| `@ExtendWith(MockitoExtension.class)` | Integración JUnit 5 + Mockito (Semana 04). |

## 7. Estructura de pruebas (skeleton)

```
src/test/java/pe/edu/iesptecnojuliaca/biblio/
  unit/
    MotoServiceUnitTest.java
    CotizacionServiceUnitTest.java
    ValidacionClienteUnitTest.java
```

Cada clase incluye:
- `@DisplayName` a nivel de clase.
- `@BeforeEach` / `@AfterEach`.
- `@Nested` por regla de negocio.
- Métodos con AAA comentado.
- `@ParameterizedTest` donde aplica (BVA/EP).
- `@Disabled("Implementación completa en Semana 04")` para no romper la suite.

## 8. Criterios de calidad de las pruebas unitarias
- Determinísticas (mismo resultado siempre).
- Rápidas (sin BD, sin servidor, sin red).
- Independientes entre sí (sin orden requerido).
- Cobren reglas críticas: marcas permitidas, stock, IGV 18%, DNI/RUC/teléfono/correo/forma de pago/términos.
- Nombres y asserts expresivos (falla entendible).

## 9. Riesgos / notas
- El proyecto trae tests previos de "biblio" (Libro/Prestamo); se mantienen intactos.
- Los cálculos monetarios usan `BigDecimal` con escala 2 y `RoundingMode.HALF_UP`.
- Las validaciones deben rechazar entradas nulas/vacías/formatos inválidos con `BadRequestException`.
