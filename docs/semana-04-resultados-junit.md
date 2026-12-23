# Semana 04 — Resultados de Pruebas Unitarias (JUnit 5)

**Proyecto:** Web catálogo y venta de motocicletas — Grupo Henvi del Sur E.I.R.L.  
**Rama:** `semana-04-desarrollo-unitarias-junit`  
**Fecha de ejecución:** 2026-12-23  
**Comando:** `.\mvnw.cmd test`

## 1. Resumen de ejecución

| Métrica | Valor |
|---|---:|
| Tests ejecutados (total) | 99 |
| Aprobados | 98 |
| Fallidos | 0 |
| Errores | 0 |
| Omitidos (Skipped) | 1 |
| Resultado Maven | **BUILD SUCCESS** |

> Nota: el único test omitido es `LibroAPITest.obtenerLibros` (marcado `@Disabled`) porque es una prueba de integración manual que requería el servidor en `localhost:8080`; no forma parte de la suite unitaria de Semana 04.

## 2. Pruebas unitarias implementadas (Semana 04)

### 2.1 `MotoServiceUnitTest` (21 tests)
- Validación de marcas permitidas: acepta **Bajaj Pulsar** y **Polux** (normaliza) y rechaza marcas no permitidas (`@ParameterizedTest @ValueSource`).
- Normalización: código a mayúsculas/trim; rechazo de precio negativo (`@CsvSource`) y stock negativo; rechazo de código duplicado.
- Filtros/listado: rechazo de rango de precio inválido (min > max); aceptación de rangos válidos/límites (`@ParameterizedTest @CsvSource`); filtrado por marca/categoría y ordenamiento (por defecto, `precioAsc`, `cilindradaDesc`).
- Interacciones verificadas con Mockito `verify(...)`/`ArgumentCaptor` sobre `MotoRepository.findAll(spec, sort)`, `existsByCodigo`, `save`, `findById`.

### 2.2 `CotizacionServiceUnitTest` (14 tests)
- Cálculo exacto de IGV 18% y total (`BigDecimal`, escala 2): casos directos y parametrizados (`@CsvSource` con subtotal/IGV/total).
- Creación de cotización: valida cálculo exacto de subtotal, IGV 18% y total al crear.
- Stock: descuenta stock válido (verifica `motoRepository.save` con stock actualizado).
- Errores: `assertThrows(BadRequestException)` por stock insuficiente y cantidad inválida; `assertThrows(ResourceNotFoundException)` por moto inexistente.
- Validación de request: request nula, sin detalles, y delegación de validaciones a `ValidacionClienteService` (verificada con `verify(...)`).

### 2.3 `ValidacionClienteUnitTest` (56 tests)
- DNI: válido 8 dígitos; inválidos por BVA/EP (`@ValueSource`: 7/9 dígitos, letras, vacío, espacios).
- RUC: válido 11 dígitos; inválidos por BVA/EP.
- Teléfono peruano: acepta 9 dígitos; rechaza 8/10, letras, vacío, formato con +51/espacios.
- Correo: acepta formatos válidos; rechaza inválidos (`@ValueSource`).
- Forma de pago: acepta y normaliza `Contado` / `Financiamiento` (`@CsvSource`); rechaza valores inválidos.
- Términos: rechaza `false`/`null`; acepta `true`.
- Regla de negocio: reconoce solo marcas permitidas (Bajaj Pulsar / Polux).

## 3. Detalle por suite (Surefire)

| Suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| pe.edu.iesptecnojuliaca.biblio.BiblioApplicationTests | 1 | 0 | 0 | 0 |
| pe.edu.iesptecnojuliaca.biblio.LibroAPITest | 1 | 0 | 0 | 1 |
| pe.edu.iesptecnojuliaca.biblio.LibroServiceTest | 1 | 0 | 0 | 0 |
| pe.edu.iesptecnojuliaca.biblio.PrestamoServiceTest | 5 | 0 | 0 | 0 |
| CotizacionService - Cálculo de IGV y total | 6 | 0 | 0 | 0 |
| CotizacionService - Creación de cotización y stock | 4 | 0 | 0 | 0 |
| CotizacionService - Validación de solicitud de cotización | 4 | 0 | 0 | 0 |
| MotoService - Obtención y existencia | 1 | 0 | 0 | 0 |
| MotoService - Validación de marca permitida | 6 | 0 | 0 | 0 |
| MotoService - Normalización y validación de datos | 6 | 0 | 0 | 0 |
| MotoService - Búsqueda y filtros | 8 | 0 | 0 | 0 |
| ValidacionCliente - Forma de pago y términos | 12 | 0 | 0 | 0 |
| ValidacionCliente - Documento DNI/RUC | 17 | 0 | 0 | 0 |
| ValidacionCliente - Teléfono y correo | 19 | 0 | 0 | 0 |
| ValidacionCliente - Reglas de marca (negocio Henvi) | 8 | 0 | 0 | 0 |
| **TOTAL** | **99** | **0** | **0** | **1** |

## 4. Análisis

- **Cobertura funcional de reglas críticas:** se validaron las reglas de negocio del dominio Henvi (solo Bajaj Pulsar/Polux), el cálculo monetario (IGV 18% con `BigDecimal`) y la protección de stock.
- **Técnicas aplicadas:** particiones de equivalencia y valores límite mediante `@ParameterizedTest` (`@CsvSource`/`@ValueSource`) para documentos, teléfono, correo, precios/rangos y totales.
- **Aislamiento:** las pruebas unitarias de servicios usan Mockito (`@Mock`, `@InjectMocks`, `verify`, `ArgumentCaptor`) sin levantar contexto Spring.
- **Resultado:** todas las pruebas ejecutables pasan en verde (**99 tests, 0 failures, 0 errors, 1 skipped**; `BUILD SUCCESS`).
- **Observación:** `LibroAPITest` era una prueba de integración dependiente de servidor externo; se marcó `@Disabled` para mantener la suite automatizada estable. Se recomienda migrarla a MockMvc en la semana de integración API.
