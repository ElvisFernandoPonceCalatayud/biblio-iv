# Semana 05 — Resultados de Pruebas de Integración (REST)

**Proyecto:** Henvi del Sur — Catálogo y venta de motocicletas (Bajaj Pulsar y Polux)  
**Rama:** `semana-05-diseno-integracion-api`  
**Fecha de ejecución:** 2026-12-23  
**Comando:** `.\mvnw.cmd test`

## 1. Resumen de ejecución (unitarias + integración)

| Métrica | Valor |
|---|---:|
| Tests ejecutados (total) | 116 |
| Aprobados | 115 |
| Fallidos | 0 |
| Errores | 0 |
| Omitidos (Skipped) | 1 |
| Resultado Maven | **BUILD SUCCESS** |
| Tiempo total | 13.525 s |

> El test omitido es `LibroAPITest.obtenerLibros` (`@Disabled`, integración manual legada dependiente de servidor externo). No pertenece al alcance de Semana 05.

## 2. Pruebas de integración implementadas

Configuración: `@SpringBootTest`, `@AutoConfigureMockMvc`, BD H2 real (configuración de `application.properties`), `@Transactional` por clase para repetibilidad/rollback.

### 2.1 `MotoApiIntegrationTest` (9 tests)
| Caso | Endpoint | Esperado | Resultado |
|---|---|---:|---:|
| Listar motos | GET `/api/motos` | 200 | PASS |
| Filtrar por marca y categoría | GET `/api/motos?marca=Bajaj%20Pulsar&categoria=Deportiva` | 200 | PASS |
| Obtener existente | GET `/api/motos/1` | 200 | PASS |
| Inexistente | GET `/api/motos/9999` | 404 | PASS |
| Crear válida | POST `/api/motos` | 201 | PASS |
| Inválida (campos/precio/stock) | POST `/api/motos` | 400 | PASS |
| Código duplicado | POST `/api/motos` (BP-NS125) | 409 | PASS |
| Actualizar | PUT `/api/motos/1` | 200 | PASS |
| Eliminar y confirmar inexistencia | DELETE `/api/motos/{id}` + GET | 204 + 404 | PASS |

### 2.2 `CotizacionApiIntegrationTest` (5 tests)
| Caso | Endpoint | Esperado | Resultado |
|---|---|---:|---:|
| Crear cotización válida, calcular IGV 18% y descontar stock | POST `/api/cotizaciones` + GET `/api/motos/4` | 201 (subtotal 14990.00, IGV 2698.20, total 17688.20) y stock 4→3 | PASS |
| Stock insuficiente | POST `/api/cotizaciones` (cantidad 999) | 400 | PASS |
| DNI inválido | POST `/api/cotizaciones` (DNI 12345) | 400 | PASS |
| Cantidad inválida | POST `/api/cotizaciones` (cantidad 0) | 400 | PASS |
| Moto inexistente | POST `/api/cotizaciones` (motoId 9999) | 404 | PASS |

### 2.3 `ContactoApiIntegrationTest` (3 tests)
| Caso | Endpoint | Esperado | Resultado |
|---|---|---:|---:|
| Consulta válida | POST `/api/contacto` | 201 | PASS |
| Campos vacíos/inválidos | POST `/api/contacto` | 400 (con errores) | PASS |
| Listar consultas | GET `/api/contacto` | 200 | PASS |

## 3. Desglose por suite (Surefire)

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
| **ContactoApiIntegrationTest** | **3** | **0** | **0** | **0** |
| **CotizacionApiIntegrationTest** | **5** | **0** | **0** | **0** |
| **MotoApiIntegrationTest** | **9** | **0** | **0** | **0** |
| **TOTAL** | **116** | **0** | **0** | **1** |

## 4. Análisis

- **Contrato HTTP validado:** se comprobaron códigos reales 200/201/204/400/404/409 y cuerpo JSON de error (`status`, `message`, `path`, `errors`).
- **Integración real:** las pruebas usan contexto Spring Boot + MockMvc + H2 real con seed; se verificó persistencia/efecto colateral (descuento de stock y recálculo de totales en servidor).
- **Regla de negocio crítica:** la cotización calcula `subtotal/IGV(18%)/total` en servidor y rechaza stock insuficiente/DNI inválido.
- **Regresión:** las 99 pruebas previas (unitarias + existentes) siguen en verde junto con las 17 nuevas de integración.
- **Conclusión:** Semana 05 aprobada (BUILD SUCCESS, 0 failures, 0 errors).
