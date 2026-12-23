# Henvi del Sur — Catálogo y Venta de Motocicletas

Aplicación web responsiva para **Grupo Henvi del Sur E.I.R.L.** (Jr. Enrique Meiggs 105, Juliaca, Puno, Perú) orientada a la exhibición y cotización de motocicletas. El sistema permite explorar el catálogo, consultar fichas técnicas, generar cotizaciones con cálculo de IGV y gestionar el inventario desde un panel administrativo.

> **Regla de negocio:** la tienda comercializa **exclusivamente motocicletas de las marcas Bajaj Pulsar y Polux**. No se ofrecen repuestos, cascos ni accesorios.

## Stack técnico

- **Java:** 21
- **Spring Boot:** 4.0.8 (Jakarta)
- **Build:** Maven Wrapper (`mvnw.cmd` / `mvnw`)
- **Backend:** Spring Web MVC, Spring Data JPA, Bean Validation
- **Vista:** Thymeleaf + Bootstrap 5 + CSS/JS propio
- **Base de datos:** H2 en memoria (con consola habilitada)
- **Datos semilla:** `src/main/resources/data.sql` (10 motos Bajaj Pulsar y Polux)

## Requisitos

- JDK 21 instalado (o compatible con la configuración del proyecto).
- Windows PowerShell (recomendado para los comandos de este README) / terminal compatible.
- Puerto `8080` libre.

## Ejecución

En Windows PowerShell, desde la raíz del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

Luego abrir: [http://localhost:8080/](http://localhost:8080/)

Consola H2 (desarrollo): [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- JDBC URL: `jdbc:h2:mem:henvidb`
- Usuario: `sa`
- Contraseña: *(vacía)*

### Compilar / verificar

```powershell
.\mvnw.cmd test-compile
```

## Módulos y páginas

| Ruta | Descripción |
|---|---|
| `/` | Catálogo principal: hero, buscador, filtros (marca/categoría/precio), ordenamiento, contador y tarjetas con stock. |
| `/moto/{id}` | Ficha técnica: especificaciones, selector de color, stock, agregar a cotización y enlace WhatsApp informativo. |
| `/cotizar` | Cotizador/carrito: edición de ítems, subtotal, IGV 18% y total; formulario de cliente con validaciones y confirmación. |
| `/contacto` | Datos de la tienda (Jr. Enrique Meiggs 105, Juliaca) y formulario de consulta con respuesta asíncrona. |
| `/admin` | Panel CRUD de motocicletas (crear/editar/eliminar con confirmación, actualización de precio/stock). |

## Endpoints API REST

Base: `/api`

### Motocicletas
| Método | Endpoint | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/motos` | Lista motos. Filtros opcionales: `q`, `marca`, `categoria`, `minPrecio`, `maxPrecio`, `orden`. | 200 |
| GET | `/api/motos/{id}` | Obtiene una moto por ID. | 200, 404 |
| POST | `/api/motos` | Crea una moto. | 201, 400, 409 (código duplicado) |
| PUT | `/api/motos/{id}` | Actualiza una moto. | 200, 400, 404 |
| DELETE | `/api/motos/{id}` | Elimina una moto. | 204, 404 |

### Cotizaciones
| Método | Endpoint | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/cotizaciones` | Lista cotizaciones. | 200 |
| GET | `/api/cotizaciones/{id}` | Obtiene cotización por ID. | 200, 404 |
| POST | `/api/cotizaciones` | Registra cotización; calcula subtotal/IGV 18%/total en servidor y descuenta stock. | 201, 400 (validación/stock insuficiente) |
| DELETE | `/api/cotizaciones/{id}` | Elimina cotización (repone stock). | 204, 404 |

### Contacto
| Método | Endpoint | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/contacto` | Lista mensajes de contacto. | 200 |
| POST | `/api/contacto` | Registra una consulta. | 201, 400 |

### Formato de error (JSON)
```json
{
  "timestamp": "2026-...",
  "status": 400,
  "error": "Bad Request",
  "message": "Detalle del error",
  "path": "/api/..."
}
```

## Estructura relevante

```text
src/main/java/pe/edu/iesptecnojuliaca/biblio/
  controller/        WebController (páginas)
  controller/api/    REST controllers
  dto/               Requests de cotización
  exception/         Excepciones y GlobalExceptionHandler
  model/             Moto, Cotizacion, DetalleCotizacion, Contacto
  repository/        JPA repositories
  service/           Lógica de negocio
src/main/resources/
  templates/         Vistas Thymeleaf
  static/css         Estilos
  static/js          JS (catálogo, cotizador, admin, contacto)
  static/img         SVG locales de motos
  data.sql           Semilla de datos
  application.properties
docs/                Documentación por semana
```

## Mapa de ramas (plan 17 semanas)

| Semana | Rama | Tema |
|---:|---|---|
| 01 | `semana-01-fundamentos-testing` | Fundamentos de testing y automatización |
| 02 | `semana-02-introduccion-junit` | Introducción a JUnit |
| 03 | `semana-03-pruebas-caja-blanca` | Diseño de pruebas unitarias (caja blanca) |
| 04 | `semana-04-pruebas-unitarias-junit` | Desarrollo de pruebas unitarias con JUnit |
| 05 | `semana-05-integracion-postman` | Pruebas de integración de APIs con Postman |
| 06 | `semana-06-automatizacion-newman` | Automatización de integración con Newman |
| 07 | `semana-07-selenium-ide` | Automatización funcional con Selenium IDE |
| 08 | `semana-08-selenium-webdriver` | Pruebas funcionales con Selenium WebDriver |
| 09 | `semana-09-llenado-formularios` | Automatización de llenado de formularios web |
| 10 | `semana-10-listas-elementos-complejos` | Listas y elementos web complejos |
| 11 | `semana-11-modales-alertas` | Modales y alertas |
| 12 | `semana-12-manejo-excepciones` | Manejo de excepciones en automatización |
| 13 | `semana-13-proyecto-integrador-1` | Proyecto integrador — Parte 1 |
| 14 | `semana-14-proyecto-integrador-2` | Proyecto integrador — Parte 2 |
| 15 | `semana-15-patron-pom` | Patrón de diseño POM |
| 16 | `semana-16-pruebas-base-datos` | Automatización de pruebas en base de datos |
| 17 | `semana-17-proyecto-final` | Presentación de proyecto final |

Ramas base/integración existentes: `Main`, `develop`, `feature/interface`, `base-web-motos`.

## Equipo / contexto académico

Proyecto desarrollado como parte del curso de Testing y Automatización de Software (17 semanas), usando la web de Henvi del Sur como caso de estudio funcional.
