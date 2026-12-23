# Semana 08 — Selenium WebDriver: inicio y primer script

**Proyecto:** Henvi del Sur — Catálogo y venta de motocicletas (Bajaj Pulsar y Polux)  
**Rama:** `semana-08-selenium-webdriver-inicio`  
**Fecha de ejecución:** 2026-12-23

## 1. Objetivo
Configurar Selenium WebDriver (Selenium 4) en el proyecto y ejecutar un primer script automatizado que valide la página principal (home) del catálogo Henvi.

## 2. Configuración del entorno

### 2.1 Dependencia (pom.xml)
- `org.seleniumhq.selenium:selenium-java` **4.25.0** (`scope=test`).
- Selenium 4 incluye **Selenium Manager**, que resuelve/gestiona el driver del navegador automáticamente (no se descarga ChromeDriver manualmente).
- Compatible con el proyecto: **Java 21** + Spring Boot 4.0.8 (verificado por compilación y ejecución).

### 2.2 Maven Surefire + perfiles (pom.xml)
Para no mezclar pruebas E2E con las unitarias/integración:

| Comando | Qué ejecuta |
|---|---|
| `.\mvnw.cmd test` | **Solo unitarias e integración** (excluye `**/selenium/**`). Uso por defecto / CI. |
| `.\mvnw.cmd test -Pselenium -Dheadless=true` | **Solo pruebas Selenium** (`**/selenium/**/*Test.java`). |
| `.\mvnw.cmd test -Pselenium -Dtest=PrimerScriptSeleniumTest -Dheadless=true` | Un test Selenium específico. |

- Propiedad `-Dheadless=true|false` (por defecto `true` en la config): controla el modo headless de Chrome.

### 2.3 Clases comunes (`src/test/java/.../selenium/common/`)
- `DriverConfig.java`: inicializa **Chrome** vía Selenium Manager (`ChromeDriver` + `ChromeOptions`).
  - Ventana `1366x768`.
  - Modo headless configurable (`-Dheadless`).
  - Args de estabilidad: `--disable-gpu`, `--no-sandbox`, `--disable-dev-shm-usage`, `--remote-allow-origins=*`.
  - Resuelve binario de Chrome en rutas comunes de Windows (o `-Dchrome.binary=...`); si no, delega a Selenium Manager/PATH.
  - Crea/expone la carpeta de capturas `target/screenshots/`.
- `ScreenshotHelper.java`: guarda capturas PNG en `target/screenshots/` con nombre seguro + timestamp.

### 2.4 Requisitos de ejecución
- Google Chrome instalado (detectado en este equipo: `C:\Program Files (x86)\Google\Chrome\Application\chrome.exe`).
- Conexión a internet en la primera ejecución (Selenium Manager puede descargar el driver compatible). Java 21 + Maven Wrapper ya provistos por el proyecto.

## 3. Primer script (`semana08/PrimerScriptSeleniumTest.java`)
- Anotación: `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)` → levanta la app real en **puerto aleatorio** (evita choque con 8080).
- Flujo:
  1. Abre `http://localhost:{port}/`.
  2. Verifica el **título** de la página (contiene "Henvi").
  3. Verifica la marca visible **"Grupo Henvi"** (elemento `#heroKicker`).
  4. Verifica visibilidad del **catálogo** (`#catalogo`) y que exista al menos una tarjeta (`[data-testid='moto-card']`, renderizada por JS).
  5. Guarda captura en `target/screenshots/`.

## 4. Ejecución y resultados

### 4.1 Prueba Selenium (headless)
Comando:
```powershell
.\mvnw.cmd test -Pselenium "-Dtest=PrimerScriptSeleniumTest" -Dheadless=true
```

Resultado (real):
- **Tests run: 1, Failures: 0, Errors: 0, Skipped: 0** — **BUILD SUCCESS** (Total time: 35.245 s).
- Título verificado: `Henvi del Sur | Catálogo de Motocicletas Bajaj Pulsar y Polux en Juliaca`.
- Captura guardada: `target/screenshots/semana08-home-catalogo_20261223-074052-874.png` (450292 bytes).
- App levantada en puerto aleatorio (ej. 51492) por `RANDOM_PORT`.
- Advertencia no bloqueante: `Unable to find CDP implementation matching 159` (Chrome 159 vs CDP de Selenium 4.25.0); no afectó la prueba (WebDriver clásico funciona). Mitigable actualizando `selenium.version` o agregando `selenium-devtools-vXX` alineado al navegador.

### 4.2 Regresión (suite por defecto, sin Selenium)
Comando:
```powershell
.\mvnw.cmd test
```

Resultado (real):
- **Tests run: 116, Failures: 0, Errors: 0, Skipped: 1** — **BUILD SUCCESS** (15.140 s).
- Las pruebas `**/selenium/**` quedaron excluidas por defecto (no se ejecutaron en la suite normal).

## 5. Conclusión
La configuración de Selenium WebDriver quedó operativa (Selenium Manager + Chrome headless, capturas en `target/screenshots/`, perfil Maven dedicado). El primer script E2E sobre la home pasa en verde y la suite existente (116 tests) sigue limpia.
