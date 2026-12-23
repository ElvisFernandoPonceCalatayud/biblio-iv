# Semana 07 — Flujo GitHub y Pruebas Funcionales con Selenium IDE

**Proyecto:** Henvi del Sur — Catálogo y venta de motocicletas (Bajaj Pulsar y Polux)  
**Rama:** `semana-07-github-selenium-ide`  
**Fecha:** 2026-12-23

## 1. Entregables

| Archivo | Descripción |
|---|---|
| `.github/workflows/ci-pruebas.yml` | Workflow de GitHub Actions: ejecuta `./mvnw test` (unitarias + integración) en `push` y `pull_request`. |
| `selenium-ide/henvi-motos.side` | Suite Selenium IDE (formato `.side` JSON) con 4 pruebas funcionales sobre `http://localhost:8080`. |
| `docs/semana-07-flujo-github-y-selenium-ide.md` | Esta guía (flujo GitHub + reproducción Selenium IDE). |

## 2. Integración Continua con GitHub Actions

### 2.1 Qué hace el workflow
- Se dispara en **cada `push`** y en **cada `pull_request`** (todas las ramas).
- Usa `ubuntu-latest` y configura **Java 21 (Temurin)** con caché Maven, alineado al `pom.xml` (`<java.version>21</java.version>`).
- Da permisos al wrapper (`chmod +x mvnw`) y ejecuta **`./mvnw test`**.
- Cubre pruebas **unitarias e integración (MockMvc + H2)**. No depende de navegador gráfico ni de servidor externo (el test legada manual permanece `@Disabled`).

### 2.2 Archivo
`.github/workflows/ci-pruebas.yml`

### 2.3 Cómo ver el resultado
1. Subir la rama a GitHub (push).
2. Ir al repositorio en GitHub → pestaña **Actions**.
3. Abrir el run "CI Pruebas (JUnit + Integracion)" del commit/PR.
4. Ver el paso **"Ejecutar pruebas unitarias e integracion"** (debe terminar en verde).

## 3. Estrategia de ramas

Se trabaja con ramas por semana/entrega, partiendo siempre de la rama de la semana anterior (o de la base estable), **sin modificar `Main` directamente**.

| Rama | Propósito |
|---|---|
| `Main` | Línea estable/base. No se modifica directamente; solo recibe cambios vía Pull Request revisado. |
| `develop` / `feature/*` | Ramas de integración/funcionalidad existentes (no se tocan fuera de su propósito). |
| `semana-01-...` a `semana-07-...` | Ramas de entrega semanal (una por semana), con trazabilidad de avances. |

Reglas prácticas:
- Crear la rama de la semana desde la anterior: `git checkout -b semana-07-github-selenium-ide`.
- No borrar ni reescribir ramas existentes (`develop`, `feature/interface`, `tema-01-...tema-16-...`).
- Cada entrega se publica con `git push -u origin <rama>` y se integra mediante Pull Request.

## 4. Commits semánticos

Formato usado:
```
<tipo>(<alcance>): <descripción breve>
```

Tipos aplicados en el proyecto:
- `feat(sX):` nueva funcionalidad (ej. módulo/catálogo/servicio).
- `test(sX):` pruebas (JUnit, integración, Postman/Newman).
- `docs(sX):` documentación y evidencias.
- `ci(sX):` automatización CI/CD (GitHub Actions) y suites de prueba funcional.
- `fix:` corrección de defectos.

Ejemplos reales del proyecto:
- `test(s05): pruebas de integracion rest y validacion http`
- `test(s06): coleccion postman, entorno y script newman`
- `ci(s07): workflow github actions y suite selenium ide`

Buenas prácticas: un commit por entrega lógica, mensaje en español claro, sin mezclar cambios no relacionados.

## 5. Pull Requests (PR)

Flujo recomendado:
1. Hacer push de la rama de la semana: `git push -u origin semana-07-github-selenium-ide`.
2. En GitHub, crear PR desde la rama de la semana hacia `Main` (o la rama base acordada).
3. Título del PR = objetivo de la semana. Descripción con: alcance, evidencia (capturas/reportes), y resultado de pruebas.
4. Verificar que el check de **GitHub Actions** (workflow `CI Pruebas`) pase en verde.
5. Revisar cambios (Files changed), resolver observaciones y hacer merge (preferible *Squash & merge* o *Merge commit* según acuerdo del equipo).

## 6. Suite Selenium IDE (`selenium-ide/henvi-motos.side`)

### 6.1 Pre-requisito
Levantar la aplicación localmente (la suite apunta a `http://localhost:8080`):
```powershell
cd C:\proyectos\biblio-iv
.\mvnw.cmd spring-boot:run
```

### 6.2 Cómo abrir y ejecutar en Selenium IDE
1. Instalar la extensión **Selenium IDE** en Chrome o Firefox.
2. Abrir Selenium IDE → **Open an existing project**.
3. Seleccionar `selenium-ide/henvi-motos.side`.
4. Verificar que la URL base del proyecto sea `http://localhost:8080` (campo *Project base URL*).
5. Ejecutar una prueba individual (botón ▶ de la prueba) o toda la suite **"Semana 07 - Suite Funcional Henvi Motos"** (Run all tests in suite).
6. La suite corre en modo secuencial (no paralelo) con timeout de 300s.

### 6.3 Casos incluidos (4 pruebas)

| # | Prueba | Flujo | Validaciones |
|---:|---|---|---|
| 1 | `01_Buscar_y_filtrar_moto_Bajaj_Pulsar` | Abre `/`, selecciona marca "Bajaj Pulsar", escribe "Pulsar" y aplica filtros | Tarjeta visible, marca = "Bajaj Pulsar", botón "Ver detalle" presente |
| 2 | `02_Ver_detalle_cambiar_color_y_agregar_a_cotizacion` | Abre `/moto/1`, cambia color a "Rojo" y agrega a cotización | Marca visible, valor del select = Rojo, toast "Motocicleta agregada a la cotización. Ver cotización" |
| 3 | `03_Completar_cotizacion_y_validar_confirmacion` | Agrega moto (`/moto/1`) → va a `/cotizar` → completa formulario (DNI, datos, distrito Juliaca, contado, términos) → confirma | Modal de confirmación visible, número de cotización presente, cliente = "Juan Perez Quispe" |
| 4 | `04_Enviar_consulta_contacto_y_validar_exito` | Abre `/contacto`, completa nombre/teléfono/correo/mensaje y envía | Bloque de éxito visible, título de éxito presente, detalle de registro presente |

### 6.4 Notas de reproducción
- Las pruebas usan selectores `id` y `data-testid` estables definidos en las plantillas.
- La prueba 3 depende de que exista stock de la moto `id=1` (seed de la app) y del carrito en `localStorage` (la prueba lo prepara agregando la moto antes).
- La prueba 4 valida el mensaje de éxito mostrado por el frontend tras el POST a `/api/contacto`.
- Si el puerto/host difiere, ajustar la **Base URL** del proyecto en Selenium IDE (no requiere editar el `.side`).

## 7. Validación realizada

- `selenium-ide/henvi-motos.side`: JSON válido (parseado), versión 2.0, 4 pruebas, 1 suite.
- `.github/workflows/ci-pruebas.yml`: YAML válido (parseado), job `tests`, Java 21, ejecuta `chmod +x mvnw && ./mvnw test`.
