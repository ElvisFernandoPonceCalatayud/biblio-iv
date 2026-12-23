# Semana 01 — Fundamentos de Testing y Automatización de Software

**Proyecto:** Web de catálogo y venta de motocicletas — Grupo Henvi del Sur E.I.R.L.  
**Ubicación:** Jr. Enrique Meiggs 105, Juliaca, Puno, Perú  
**Rama:** `semana-01-fundamentos-testing`  
**Base técnica:** Spring Boot 4.0.8 · Java 21 · Maven (`mvnw.cmd`) · Thymeleaf · Spring Data JPA · H2 (en memoria) · Bootstrap 5

## 1. Contexto del producto

Aplicación web responsiva para la comercialización exclusiva de **motocicletas** de las marcas **Bajaj Pulsar** y **Polux**. El sistema permite explorar el catálogo, ver la ficha técnica, armar una cotización (con cálculo de IGV 18% en servidor) y registrar consultas de contacto. Incluye un panel administrativo para CRUD de motocicletas.

**Regla de negocio estricta:** solo se comercializan motocicletas Bajaj Pulsar y Polux. **No** se venden ni se publican repuestos, cascos, accesorios ni servicios ajenos al catálogo de motos.

## 2. Objetivos de calidad

- **Funcionalidad correcta:** el catálogo, filtros, cotización y CRUD operan según las reglas de negocio (marcas permitidas, stock, cálculos).
- **Confiabilidad de datos:** el subtotal, IGV (18%) y total se calculan en el servidor; el stock se descuenta al confirmar cotización y se valida ante insuficiencia.
- **Integridad de API:** endpoints REST responden con códigos HTTP correctos (200/201/204/400/404/409) y errores JSON consistentes.
- **Usabilidad y responsividad:** interfaz usable en móvil, tableta y escritorio (Bootstrap 5 + CSS propio), con formularios claros y mensajes de confirmación/error.
- **Seguridad funcional básica:** validación de entrada (DNI/RUC/teléfono/correo/campos obligatorios) en cliente y servidor (Bean Validation).
- **Mantenibilidad:** código organizado por capas (controller/service/repository/model/dto/exception) y pruebas automatizadas por nivel.

## 3. Alcance

| Área | Incluido |
|---|---|
| Catálogo | Listado de motos Bajaj Pulsar y Polux, búsqueda por texto, filtros (marca, categoría, rango de precio), ordenamiento, contador de resultados, badge de stock. |
| Ficha de moto | Detalle técnico, selector de color, indicador de stock, agregar a cotización, enlace informativo WhatsApp. |
| Cotización | Carrito/cotizador dinámico, edición de cantidades, cálculo subtotal/IGV 18%/total, formulario cliente (DNI/RUC, teléfono, correo, distrito, forma de pago, términos), confirmación. |
| Contacto | Datos de tienda (Jr. Enrique Meiggs 105, Juliaca) y formulario de consulta con respuesta asíncrona y confirmación. |
| Administración | CRUD de motocicletas, actualización de precio/stock, confirmación de eliminación (modal). |
| API REST | `/api/motos`, `/api/cotizaciones`, `/api/contacto` con validaciones y manejo de errores JSON. |
| Datos | Semilla H2 con 10 motos (Bajaj Pulsar y Polux), imágenes SVG locales. |
| Pruebas | Unitarias, integración/API, funcionales E2E y validación de BD (planificadas por semanas). |

## 4. Fuera de alcance

- Venta o publicación de **repuestos, cascos, accesorios** o cualquier producto que no sea motocicleta Bajaj Pulsar/Polux.
- Pasarela de pagos real, facturación electrónica SUNAT, integración bancaria real.
- Autenticación/autorización productiva (login real, roles, OAuth) más allá de lo requerido en semanas posteriores.
- Envío real de WhatsApp/correo/SMS (solo enlaces/mensajes informativos o simulados).
- Despliegue productivo en infraestructura cloud (el objetivo es ejecución local y evidencia de pruebas).
- Pruebas de carga/rendimiento a escala productiva (solo nociones básicas si aplica).

## 5. Pirámide de pruebas aplicada

```
        /\
       /E2E\        Funcionales UI (Selenium + TestNG)
      /------\      Flujos críticos: catálogo, cotizar, contacto, admin
     /  API   \     Integración/API (MockMvc + Postman/Newman)
    /----------\    Contratos REST, códigos HTTP, validaciones, JSON
   / Unitarias  \   Unitarias (JUnit 5 + Mockito)
  /--------------\  Servicios, reglas de negocio, cálculos, validaciones
```

| Nivel | Herramientas | Objetivo en este proyecto | Ejemplos |
|---|---|---|---|
| Unitaria | JUnit 5, Mockito, AssertJ | Validar reglas de negocio aisladas y cálculos determinísticos. | Cálculo IGV/total; validación de marca permitida (Bajaj/Polux); descuento de stock; rechazo por stock insuficiente; validación DNI/RUC. |
| Integración / API | Spring MockMvc, Postman, Newman | Verificar contratos REST, persistencia JPA/H2 y errores JSON. | `GET /api/motos` con filtros; `POST /api/motos` 201/400/409; `POST /api/cotizaciones` calcula totales y descuenta stock; 404/400 JSON consistente. |
| Funcional E2E | Selenium WebDriver, TestNG | Validar flujos de usuario extremo a extremo sobre la UI real. | Filtrar catálogo; abrir ficha; agregar a cotización; completar formulario y confirmar; enviar contacto; CRUD admin con modal. |
| BD / Datos | SQL (H2), JPA/Hibernate, consultas de verificación | Confirmar integridad de datos, constraints y efectos de operaciones. | Semilla cargada; unicidad de `codigo`; descuento/reposición de stock; integridad de cotización-detalle. |

## 6. Criterios de entrada y salida

### Criterios de entrada (para iniciar ejecución de pruebas)
- Código compila: `.\mvnw.cmd test-compile` sin errores.
- Aplicación levanta localmente: `.\mvnw.cmd spring-boot:run`.
- Base H2 inicializa con `data.sql` (10 motos de Bajaj Pulsar y Polux).
- Ambiente de prueba definido (URL base, navegador/driver para E2E, colección Postman/Newman).
- Casos de prueba diseñados y datos de prueba identificados.
- Sin defectos bloqueantes abiertos del nivel anterior.

### Criterios de salida (para dar por aceptada la entrega semanal)
- 100% de casos críticos ejecutados; ≥ 95% de casos planificados ejecutados.
- Tasa de éxito de casos críticos: 100%. Tasa de éxito general: ≥ 90%.
- 0 defectos críticos/altos abiertos (severity alta/bloqueante).
- Evidencias adjuntas (capturas, reportes Surefire/TestNG/Newman, logs).
- Defectos encontrados registrados con pasos, resultado esperado/obtenido y severidad.
- `.\mvnw.cmd test-compile` (y suite correspondiente) en verde.

## 7. Métricas QA

| Métrica | Fórmula / Definición | Meta |
|---|---|---|
| Cobertura de requisitos | (Requisitos con ≥1 caso / Requisitos totales) × 100 | 100% requisitos críticos |
| Cobertura de código (unitaria) | % líneas/ramas cubiertas por JUnit (JaCoCo cuando se integre) | ≥ 70% servicios/reglas de negocio |
| Tasa de éxito de pruebas | (Casos aprobados / Casos ejecutados) × 100 | ≥ 90% general; 100% críticos |
| Densidad de defectos | Defectos confirmados / módulo funcional probado | Tendencia decreciente por semana |
| Defectos críticos abiertos | Conteo severity bloqueante/alta sin cerrar | 0 al cierre de semana |
| Tasa de detección temprana | Defectos hallados en unit/integración / total defectos | ≥ 60% antes de E2E |
| Tiempo de ejecución de suite | Duración total de la suite automatizada | Registrado por semana (base para regresión) |
| Efectividad de corrección | (Defectos corregidos y verificados / Defectos reportados) × 100 | ≥ 95% |

## 8. Plan de 17 semanas y ramas

| Semana | Tema | Rama | Enfoque principal |
|---:|---|---|---|
| 01 | Socialización del Sílabo y Fundamentos de Testing y Automatización de Software | `semana-01-fundamentos-testing` | Plan de calidad, alcance, pirámide, métricas y mapa de ramas. |
| 02 | Introducción a JUnit — Configuración en el IDE | `semana-02-introduccion-junit` | Configuración JUnit 5, primeras pruebas unitarias, estructura de tests. |
| 03 | Diseño de pruebas unitarias (caja blanca) | `semana-03-pruebas-caja-blanca` | Caminos, condiciones y cobertura sobre servicios/reglas. |
| 04 | Desarrollo de pruebas unitarias con JUnit | `semana-04-pruebas-unitarias-junit` | Suite unitaria de servicios (moto/cotización/contacto). |
| 05 | Pruebas de integración de APIs con Postman | `semana-05-integracion-postman` | Colección Postman para `/api/motos`, `/cotizaciones`, `/contacto`. |
| 06 | Automatización de pruebas de integración con Newman | `semana-06-automatizacion-newman` | Ejecución CLI Newman, reportes y criterios de salida. |
| 07 | Automatización de pruebas funcionales con Selenium IDE | `semana-07-selenium-ide` | Grabación/ajuste de flujos críticos en Selenium IDE. |
| 08 | Pruebas funcionales con Selenium WebDriver | `semana-08-selenium-webdriver` | Scripts WebDriver (Java) para catálogo/cotización/contacto. |
| 09 | Automatización del llenado de formularios web | `semana-09-llenado-formularios` | Formularios cotización/contacto, validaciones y datos. |
| 10 | Automatización de listas y elementos web complejos | `semana-10-listas-elementos-complejos` | Filtros, combos, tablas admin, modales, badges dinámicos. |
| 11 | Automatización de modales y alertas | `semana-11-modales-alertas` | Modal confirmación/eliminación, alertas y mensajes. |
| 12 | Manejo de excepciones en automatización | `semana-12-manejo-excepciones` | Esperas, stale elements, manejo robusto de fallos. |
| 13 | Proyecto integrador — Parte 1 | `semana-13-proyecto-integrador-1` | Integración de suites unitarias + API + E2E (avance). |
| 14 | Proyecto integrador — Parte 2 | `semana-14-proyecto-integrador-2` | Consolidación, refactor de pruebas y cobertura. |
| 15 | El patrón de diseño POM | `semana-15-patron-pom` | Page Object Model para pruebas Selenium mantenibles. |
| 16 | Automatización de pruebas en base de datos | `semana-16-pruebas-base-datos` | Validación SQL/H2: seed, constraints, stock, integridad. |
| 17 | Presentación de proyecto final | `semana-17-proyecto-final` | Demo, evidencias, métricas y cierre de calidad. |

## 9. Entregables de esta semana

- `docs/semana-01-fundamentos-testing.md` (este documento).
- `README.md` actualizado con descripción, ejecución, endpoints y mapa de ramas.
- Compilación verificada con `.\mvnw.cmd test-compile`.
