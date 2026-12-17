# ============================================================================
# Script: crear-ramas-silabo.ps1
# Proyecto: biblio-iv
# Proposito: crear de forma secuencial y acumulada las 16 ramas del silabo
#            de pruebas automatizadas, agregando documentacion/codigo/pruebas
#            reales en cada rama y confirmando con git add . + git commit.
# Uso:       powershell -ExecutionPolicy Bypass -File .\crear-ramas-silabo.ps1
# ============================================================================

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $repoRoot

if (-not (Test-Path (Join-Path $repoRoot ".git"))) {
    throw "Este script debe ejecutarse dentro del repositorio biblio-iv."
}

$ramas = @(
    "tema-01-fundamentos-qa-qc-testing",
    "tema-02-diseno-pruebas-unitarias-caja-blanca",
    "tema-03-desarrollo-pruebas-unitarias-junit",
    "tema-04-diseno-pruebas-integracion-postman",
    "tema-05-automatizacion-integracion-newman",
    "tema-06-automatizacion-funcionales-selenium-ide",
    "tema-07-pruebas-funcionales-selenium-webdriver",
    "tema-08-manejo-elementos-selenium-webdriver",
    "tema-09-interacciones-elementos-web",
    "tema-10-localizadores-avanzados-selenium",
    "tema-11-sincronizacion-esperas-selenium",
    "tema-12-manejo-excepciones-selenium",
    "tema-13-patrones-diseno-pom",
    "tema-14-ciclo-vida-pruebas-testng",
    "tema-15-pruebas-automatizadas-base-datos",
    "tema-16-proyecto-final-biblio-iv"
)

function Write-Utf8File {
    param(
        [Parameter(Mandatory = $true)][string]$RelativePath,
        [Parameter(Mandatory = $true)][string]$Content
    )
    $fullPath = Join-Path $repoRoot $RelativePath
    $dir = Split-Path -Parent $fullPath
    if (-not (Test-Path $dir)) {
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
    }
    $normalized = $Content -replace "`r`n", "`n"
    $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllText($fullPath, $normalized, $utf8NoBom)
    Write-Host "    + $RelativePath"
}

function New-TemaBranch {
    param(
        [Parameter(Mandatory = $true)][string]$Name,
        [Parameter(Mandatory = $true)][string]$Message,
        [Parameter(Mandatory = $true)][scriptblock]$Writer
    )
    Write-Host ""
    Write-Host "==> Creando rama $Name"
    git checkout -b $Name
    if ($LASTEXITCODE -ne 0) { throw "No se pudo crear la rama $Name" }
    & $Writer
    git add .
    if ($LASTEXITCODE -ne 0) { throw "git add fallo en $Name" }
    git commit -m $Message
    if ($LASTEXITCODE -ne 0) { throw "git commit fallo en $Name" }
}

$baseBranch = (git rev-parse --abbrev-ref HEAD).Trim()
if ($LASTEXITCODE -ne 0) { throw "No se pudo determinar la rama base actual." }
Write-Host "Rama base actual: $baseBranch"

$ramasExistentes = @(git branch --format="%(refname:short)")
foreach ($rama in $ramas) {
    if ($ramasExistentes -contains $rama) {
        throw "La rama '$rama' ya existe. Eliminala o ejecuta el script desde una base limpia."
    }
}

# ============================================================================
# CONTENIDO DE LAS 16 SESIONES
# ============================================================================

function Tema01 {
    Write-Utf8File "docs/sesiones/tema-01-fundamentos-qa-qc-testing.md" @'
# Tema 01 - Fundamentos de QA/QC y Testing

**Proyecto:** biblio-iv (BiblioTech)  
**Objetivo:** distinguir aseguramiento de calidad (QA) y control de calidad (QC), y definir los casos de prueba y criterios de aceptación iniciales de biblio-iv.

## 1. QA vs. QC

| Concepto | Enfoque | Pregunta clave | Actividades en biblio-iv |
|---|---|---|---|
| QA (Aseguramiento de la Calidad) | Preventivo, orientado al proceso | ¿Estamos construyendo el producto correctamente? | Definir criterios de aceptación, revisiones de codigo, estandares de pruebas |
| QC (Control de la Calidad) | Correctivo, orientado al producto | ¿El producto cumple lo esperado? | Ejecutar pruebas unitarias, de API y E2E; registrar defectos |

## 2. Terminologia esencial

- **Error:** equivocacion humana al escribir codigo o definir un requisito.
- **Defecto (bug):** imperfeccion presente en el codigo o documento.
- **Fallo:** manifestacion del defecto durante la ejecucion.
- **Caso de prueba:** conjunto de precondiciones, entradas, pasos y resultado esperado.
- **Criterio de aceptacion:** condicion que debe cumplirse para considerar terminada una historia o funcionalidad.

## 3. Casos de prueba iniciales de biblio-iv

| ID | Funcionalidad | Entrada | Resultado esperado |
|---|---|---|---|
| CP-01 | Listar libros | GET /libros | HTTP 200 y lista con 3 libros |
| CP-02 | Obtener libro existente | GET /libros/2 | HTTP 200 y titulo "Spring Boot basico" |
| CP-03 | Obtener libro inexistente | GET /libros/99 | Respuesta controlada sin romper la aplicacion |
| CP-04 | Prestamo sin stock | stock = 0 | Prestamo DENEGADO |
| CP-05 | Lector inactivo | lectorActivo = false | Prestamo DENEGADO |
| CP-06 | Limite de prestamos | prestamosActivos = 3 | Prestamo DENEGADO |
| CP-07 | Prestamo valido | stock > 0, activo, prestamos < 3 | Prestamo AUTORIZADO |
| CP-08 | Estudiante inexistente | idEstudiante = 999 | Prestamo DENEGADO |

## 4. Criterios de aceptacion (formato Given/When/Then)

### CA-01 - Catalogo disponible
- **Given** que la aplicacion Spring Boot esta iniciada,
- **When** un cliente solicita `GET /libros`,
- **Then** recibe HTTP 200 con un arreglo JSON de 3 libros.

### CA-02 - Evaluacion de prestamo
- **Given** un estudiante registrado y activo con menos de 3 prestamos,
- **When** se evalua el prestamo con stock disponible,
- **Then** la API responde HTTP 200 con el mensaje "Prestamo AUTORIZADO".

### CA-03 - Rechazo por stock
- **Given** un libro sin stock,
- **When** se evalua el prestamo,
- **Then** la API responde HTTP 400 con el mensaje "Prestamo DENEGADO".

## 5. Plantilla para nuevos casos

```text
ID:
Modulo:
Escenario:
Precondiciones:
Datos de entrada:
Pasos:
Resultado esperado:
Prioridad (Alta/Media/Baja):
Criterio de aceptacion relacionado:
```
'@

    Write-Utf8File "docs/sesiones/tema-01-casos-prueba-biblio-iv.csv" @'
ID,Modulo,Escenario,Precondicion,Entrada,Resultado esperado,Prioridad,Criterio de aceptacion
CP-01,Catalogo,Listar todos los libros,Aplicacion iniciada,GET /libros,HTTP 200 con 3 libros en JSON,Alta,CA-01
CP-02,Catalogo,Obtener libro por ID,Aplicacion iniciada,GET /libros/2,HTTP 200 con titulo Spring Boot basico,Alta,CA-01
CP-03,Catalogo,Libro inexistente,Aplicacion iniciada,GET /libros/99,Respuesta controlada sin excepcion no manejada,Media,CA-01
CP-04,Prestamos,Prestamo sin stock,Estudiante activo,stock=0; prestamosActivos=0,Prestamo DENEGADO,Alta,CA-03
CP-05,Prestamos,Lector inactivo,Stock disponible,lectorActivo=false,Prestamo DENEGADO,Alta,CA-03
CP-06,Prestamos,Excede limite de prestamos,Estudiante activo,prestamosActivos=3,Prestamo DENEGADO,Alta,CA-03
CP-07,Prestamos,Prestamo valido,Estudiante activo,stock=1; prestamosActivos=2,Prestamo AUTORIZADO,Alta,CA-02
CP-08,Prestamos,Estudiante inexistente,Aplicacion iniciada,idEstudiante=999,Prestamo DENEGADO,Media,CA-03
'@
}

function Tema02 {
    Write-Utf8File "docs/sesiones/tema-02-diseno-pruebas-unitarias-caja-blanca.md" @'
# Tema 02 - Diseno de pruebas unitarias: camino basico y caja blanca

**Objetivo:** aplicar analisis de camino basico y cobertura de ramas sobre el codigo de biblio-iv.

## 1. Metodo analizado: PrestamoService.puedePrestar

```java
public boolean puedePrestar(int stock, boolean lectorActivo, int prestamosActivos) {
    if (stock <= 0) return false;              // D1
    if (!lectorActivo) return false;           // D2
    if (prestamosActivos >= 3) return false;  // D3
    return true;
}
```

### Complejidad ciclomatica de McCabe

`V(G) = N - E + 2` o, para decisiones binarias, `V(G) = D + 1`.

- Decisiones: D1, D2 y D3 -> `D = 3`
- Complejidad: `V(G) = 3 + 1 = 4`
- Caminos independientes minimos: **4**

## 2. Caminos independientes

| Camino | Condiciones | Resultado |
|---|---|---|
| CB-01 | stock <= 0 | false |
| CB-02 | stock > 0 y lectorActivo = false | false |
| CB-03 | stock > 0, activo, prestamosActivos >= 3 | false |
| CB-04 | stock > 0, activo, prestamosActivos < 3 | true |

## 3. Valores frontera

- `stock`: 0, 1, -1
- `prestamosActivos`: 2, 3, 4
- `lectorActivo`: true, false

## 4. Cobertura esperada

| Metrica | Objetivo |
|---|---|
| Cobertura de sentencias | 100% de puedePrestar |
| Cobertura de ramas | 100% (4 caminos) |
| Casos minimos | 4 casos independientes + fronteras |

La implementacion automatizada de estos caminos se encuentra en
`src/test/java/pe/edu/iesptecnojuliaca/biblio/CaminoBasicoPrestamoTest.java`.
'@

    Write-Utf8File "src/test/java/pe/edu/iesptecnojuliaca/biblio/CaminoBasicoPrestamoTest.java" @'
package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;
import pe.edu.iesptecnojuliaca.biblio.service.PrestamoService;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaminoBasicoPrestamoTest {

    private PrestamoService prestamoService;

    @BeforeEach
    void setUp() {
        prestamoService = new PrestamoService(new EstudianteRepository());
    }

    @Test
    @DisplayName("CB-01: stock menor o igual a cero deniega el prestamo")
    void caminoBasico01StockSinDisponibilidad() {
        assertFalse(prestamoService.puedePrestar(0, true, 0));
        assertFalse(prestamoService.puedePrestar(-1, true, 0));
    }

    @Test
    @DisplayName("CB-02: lector inactivo deniega el prestamo aunque exista stock")
    void caminoBasico02LectorInactivo() {
        assertFalse(prestamoService.puedePrestar(2, false, 0));
    }

    @Test
    @DisplayName("CB-03: tres o mas prestamos activos deniegan el prestamo")
    void caminoBasico03LimiteDePrestamos() {
        assertFalse(prestamoService.puedePrestar(2, true, 3));
        assertFalse(prestamoService.puedePrestar(2, true, 4));
    }

    @Test
    @DisplayName("CB-04: condiciones validas autorizan el prestamo")
    void caminoBasico04PrestamoAutorizado() {
        assertTrue(prestamoService.puedePrestar(1, true, 0));
        assertTrue(prestamoService.puedePrestar(2, true, 2));
    }
}
'@
}

function Tema03 {
    Write-Utf8File "docs/sesiones/tema-03-desarrollo-pruebas-unitarias-junit.md" @'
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
'@

    Write-Utf8File "src/test/java/pe/edu/iesptecnojuliaca/biblio/JunitArrangeActAssertTest.java" @'
package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;
import pe.edu.iesptecnojuliaca.biblio.repository.LibroRepository;
import pe.edu.iesptecnojuliaca.biblio.service.LibroService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class JunitArrangeActAssertTest {

    private LibroService libroService;

    @BeforeEach
    void setUp() {
        // Arrange comun para todas las pruebas de la clase
        LibroRepository libroRepository = new LibroRepository();
        libroService = new LibroService(libroRepository);
    }

    @Test
    @DisplayName("listarLibros devuelve el catalogo completo con tres libros")
    void listarLibrosDevuelveCatalogoCompleto() {
        // Act
        List<Libro> libros = libroService.listarLibros();

        // Assert
        assertAll(
                () -> assertEquals(3, libros.size()),
                () -> assertEquals("Java desde cero", libros.get(0).getTitulo()),
                () -> assertEquals("Testing de Software", libros.get(2).getTitulo())
        );
    }

    @Test
    @DisplayName("obtenerLibro devuelve el libro correspondiente al ID 2")
    void obtenerLibroPorIdExistente() {
        // Act
        Libro libro = libroService.obtenerLibro(2);

        // Assert
        assertNotNull(libro);
        assertEquals("Spring Boot basico", libro.getTitulo());
        assertEquals("Ana Torres", libro.getAutor());
        assertEquals(2025, libro.getAnio());
    }

    @Test
    @DisplayName("obtenerLibro devuelve null cuando el ID esta fuera de rango")
    void obtenerLibroPorIdInexistente() {
        // Act
        Libro libro = libroService.obtenerLibro(99);

        // Assert
        assertNull(libro);
    }
}
'@
}

function Tema04 {
    Write-Utf8File "docs/sesiones/tema-04-diseno-pruebas-integracion-postman.md" @'
# Tema 04 - Diseno de pruebas de integracion con Postman

**Objetivo:** disenar y ejecutar pruebas de integracion sobre la API REST de biblio-iv.

## 1. Endpoints a probar

| Metodo | Endpoint | Proposito | Codigo esperado |
|---|---|---|---|
| GET | `/libros` | Listar catalogo | 200 |
| GET | `/libros/{id}` | Obtener un libro | 200 |
| GET | `/api/prestamos/evaluar?idEstudiante=1&stock=1&prestamosActivos=0` | Evaluar prestamo | 200 |

## 2. Coleccion Postman

Importar `postman/biblio-iv.postman_collection.json` en Postman y ejecutar la carpeta **Biblioteca**.

### Pruebas incluidas

1. **Listar libros:** valida estado 200, cuerpo JSON no vacio y arreglo de 3 elementos.
2. **Obtener libro por ID:** valida estado 200 y titulo del libro solicitado.
3. **Evaluar prestamo:** valida estado esperado segun los parametros enviados.

## 3. Ejemplo de script de prueba

```javascript
pm.test("Estado HTTP 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Respuesta JSON con libros", function () {
    const libros = pm.response.json();
    pm.expect(libros).to.be.an("array").that.is.not.empty;
});
```

## 4. Ejecucion manual

1. Iniciar la aplicacion: `.\mvnw.cmd spring-boot:run`
2. Abrir Postman, importar la coleccion y seleccionar el entorno local.
3. Ejecutar cada request o la coleccion completa con Collection Runner.
'@

    Write-Utf8File "postman/biblio-iv.postman_collection.json" @'
{
  "info": {
    "name": "biblio-iv - API Biblioteca",
    "_postman_id": "biblio-iv-tema-04",
    "description": "Coleccion de pruebas de integracion para la API de BiblioTech.",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Biblioteca",
      "item": [
        {
          "name": "01 - Listar libros",
          "event": [
            {
              "listen": "test",
              "script": {
                "type": "text/javascript",
                "exec": [
                  "pm.test('Estado HTTP 200', function () { pm.response.to.have.status(200); });",
                  "pm.test('Lista con tres libros', function () {",
                  "    const libros = pm.response.json();",
                  "    pm.expect(libros).to.be.an('array').with.lengthOf(3);",
                  "    pm.expect(libros[0]).to.have.property('titulo');",
                  "});"
                ]
              }
            }
          ],
          "request": {
            "method": "GET",
            "header": [],
            "url": {
              "raw": "{{baseUrl}}/libros",
              "host": ["{{baseUrl}}"],
              "path": ["libros"]
            }
          }
        },
        {
          "name": "02 - Obtener libro por ID",
          "event": [
            {
              "listen": "test",
              "script": {
                "type": "text/javascript",
                "exec": [
                  "pm.test('Estado HTTP 200', function () { pm.response.to.have.status(200); });",
                  "pm.test('Titulo del libro', function () {",
                  "    const libro = pm.response.json();",
                  "    pm.expect(libro.titulo).to.eql('Spring Boot basico');",
                  "});"
                ]
              }
            }
          ],
          "request": {
            "method": "GET",
            "header": [],
            "url": {
              "raw": "{{baseUrl}}/libros/2",
              "host": ["{{baseUrl}}"],
              "path": ["libros", "2"]
            }
          }
        },
        {
          "name": "03 - Evaluar prestamo autorizado",
          "event": [
            {
              "listen": "test",
              "script": {
                "type": "text/javascript",
                "exec": [
                  "pm.test('Estado HTTP 200', function () { pm.response.to.have.status(200); });",
                  "pm.test('Mensaje de autorizacion', function () {",
                  "    pm.expect(pm.response.text()).to.include('AUTORIZADO');",
                  "});"
                ]
              }
            }
          ],
          "request": {
            "method": "GET",
            "header": [],
            "url": {
              "raw": "{{baseUrl}}/api/prestamos/evaluar?idEstudiante=1&stock=1&prestamosActivos=0",
              "host": ["{{baseUrl}}"],
              "path": ["api", "prestamos", "evaluar"],
              "query": [
                { "key": "idEstudiante", "value": "1" },
                { "key": "stock", "value": "1" },
                { "key": "prestamosActivos", "value": "0" }
              ]
            }
          }
        },
        {
          "name": "04 - Evaluar prestamo denegado por stock",
          "event": [
            {
              "listen": "test",
              "script": {
                "type": "text/javascript",
                "exec": [
                  "pm.test('Estado HTTP 400', function () { pm.response.to.have.status(400); });",
                  "pm.test('Mensaje de denegacion', function () {",
                  "    pm.expect(pm.response.text()).to.include('DENEGADO');",
                  "});"
                ]
              }
            }
          ],
          "request": {
            "method": "GET",
            "header": [],
            "url": {
              "raw": "{{baseUrl}}/api/prestamos/evaluar?idEstudiante=1&stock=0&prestamosActivos=0",
              "host": ["{{baseUrl}}"],
              "path": ["api", "prestamos", "evaluar"],
              "query": [
                { "key": "idEstudiante", "value": "1" },
                { "key": "stock", "value": "0" },
                { "key": "prestamosActivos", "value": "0" }
              ]
            }
          }
        }
      ]
    }
  ]
}
'@
}

function Tema05 {
    Write-Utf8File "docs/sesiones/tema-05-automatizacion-integracion-newman.md" @'
# Tema 05 - Automatizacion de la integracion con Newman

**Objetivo:** ejecutar la coleccion de Postman desde la linea de comandos con Newman e integrarla en un flujo repetible.

## 1. Que aporta Newman

- Ejecuta colecciones Postman sin abrir la interfaz grafica.
- Permite seleccionar entornos y variables.
- Genera reportes de consola, JUnit y HTML.
- Devuelve codigo de salida distinto de cero cuando alguna prueba falla, lo que facilita CI.

## 2. Instalacion

```powershell
npm install -g newman
npm install -g newman-reporter-htmlextra
newman --version
```

## 3. Estructura agregada

```text
postman/
  biblio-iv.postman_collection.json
  biblio-iv.postman_environment.json
scripts/
  ejecutar-newman.ps1
```

## 4. Ejecucion

Con la aplicacion levantada en `http://localhost:8080`:

```powershell
.\scripts\ejecutar-newman.ps1
```

O directamente:

```powershell
newman run postman/biblio-iv.postman_collection.json `
  -e postman/biblio-iv.postman_environment.json `
  --reporters cli,junit `
  --reporter-junit-export newman/reportes/resultado.xml
```

## 5. Interpretacion de resultados

| Resultado | Significado |
|---|---|
| Exit code 0 | Todas las aserciones pasaron |
| Exit code 1 | Al menos una asercion o request fallo |
| Requests fallidos = 0 | No hubo errores de red ni de conexion |
'@

    Write-Utf8File "postman/biblio-iv.postman_environment.json" @'
{
  "id": "biblio-iv-env-local",
  "name": "biblio-iv local",
  "values": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8080",
      "type": "default",
      "enabled": true
    },
    {
      "key": "idLibro",
      "value": "2",
      "type": "default",
      "enabled": true
    }
  ],
  "_postman_variable_scope": "environment"
}
'@

    Write-Utf8File "scripts/ejecutar-newman.ps1" @'
param(
    [string]$Coleccion = "postman/biblio-iv.postman_collection.json",
    [string]$Entorno = "postman/biblio-iv.postman_environment.json",
    [string]$CarpetaReportes = "newman/reportes"
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $repoRoot

if (-not (Get-Command newman -ErrorAction SilentlyContinue)) {
    throw "Newman no esta instalado. Ejecuta: npm install -g newman newman-reporter-htmlextra"
}

New-Item -ItemType Directory -Path $CarpetaReportes -Force | Out-Null

$reporteXml = Join-Path $CarpetaReportes "biblio-iv-junit.xml"
$reporteHtml = Join-Path $CarpetaReportes "biblio-iv-reporte.html"

Write-Host "Ejecutando coleccion Postman con Newman..."
newman run $Coleccion `
    -e $Entorno `
    --reporters cli,junit,htmlextra `
    --reporter-junit-export $reporteXml `
    --reporter-htmlextra-export $reporteHtml

$codigo = $LASTEXITCODE
if ($codigo -eq 0) {
    Write-Host "Newman finalizo correctamente. Reportes en $CarpetaReportes"
} else {
    Write-Warning "Newman detecto fallos (exit code $codigo). Revisa los reportes en $CarpetaReportes"
}
exit $codigo
'@
}

function Tema06 {
    Write-Utf8File "docs/sesiones/tema-06-automatizacion-funcionales-selenium-ide.md" @'
# Tema 06 - Automatizacion de pruebas funcionales con Selenium IDE

**Objetivo:** grabar y reproducir un flujo funcional de biblio-iv con Selenium IDE, dejando un archivo `.side` versionado.

## 1. Flujo automatizado

1. Abrir `http://localhost:8080/`.
2. Esperar a que se muestre la seccion de sesiones (`#sesiones`).
3. Verificar el titulo "Ruta de aprendizaje".
4. Comprobar que existen 16 tarjetas (`.tarjeta`).
5. Hacer clic en la primera tarjeta para abrir el modal de detalle.
6. Verificar que el modal muestra la sesion 01.

## 2. Archivo del proyecto Selenium IDE

El flujo esta guardado en `selenium/tema-06-biblio.side`. Para usarlo:

1. Instalar la extension Selenium IDE en Chrome, Firefox o Edge.
2. Abrir Selenium IDE y elegir **Open an existing project**.
3. Seleccionar `selenium/tema-06-biblio.side`.
4. Iniciar la aplicacion con `.\mvnw.cmd spring-boot:run`.
5. Ejecutar el test **Panel del silabo - abrir y verificar sesiones**.

## 3. Comandos utilizados

| Comando | Uso |
|---|---|
| `open` | Navega a la URL base |
| `waitForElementPresent` | Espera a que el elemento exista |
| `assertText` | Verifica el texto visible |
| `assertElementPresent` | Comprueba la presencia de un elemento |
| `click` | Realiza clic sobre una tarjeta |
| `assertVisible` | Verifica que el modal sea visible |

## 4. Exportacion

Selenium IDE permite exportar el caso a Java/JUnit. Esa exportacion sirve como base para los temas 07 en adelante, donde se migra a Selenium WebDriver con Page Object Model.
'@

    Write-Utf8File "selenium/tema-06-biblio.side" @'
{
  "id": "5f0c7a9e-2b1d-4a8f-9e6c-biblio-iv-tema06",
  "version": "2.0",
  "name": "biblio-iv - Tema 06 Selenium IDE",
  "url": "http://localhost:8080/",
  "tests": [
    {
      "id": "t06-panel-silabo",
      "name": "Panel del silabo - abrir y verificar sesiones",
      "commands": [
        {
          "id": "cmd-01",
          "command": "open",
          "target": "/",
          "value": ""
        },
        {
          "id": "cmd-02",
          "command": "waitForElementPresent",
          "target": "css=#sesiones",
          "value": "10000"
        },
        {
          "id": "cmd-03",
          "command": "assertText",
          "target": "css=#titulo-sesiones",
          "value": "Ruta de aprendizaje"
        },
        {
          "id": "cmd-04",
          "command": "assertElementPresent",
          "target": "css=#grid-sesiones .tarjeta",
          "value": ""
        },
        {
          "id": "cmd-05",
          "command": "assertText",
          "target": "css=#metrica-leidas",
          "value": "0/16"
        },
        {
          "id": "cmd-06",
          "command": "click",
          "target": "css=#grid-sesiones .tarjeta",
          "value": ""
        },
        {
          "id": "cmd-07",
          "command": "waitForElementVisible",
          "target": "css=#modal.abierto",
          "value": "5000"
        },
        {
          "id": "cmd-08",
          "command": "assertText",
          "target": "css=#modal-titulo",
          "value": "Sesion 01 · Fundamentos de QA/QC"
        }
      ]
    }
  ],
  "suites": [
    {
      "id": "suite-biblio-iv",
      "name": "BiblioTech - Suite funcional",
      "persistSession": false,
      "parallel": false,
      "timeout": 300,
      "tests": ["t06-panel-silabo"]
    }
  ],
  "urls": ["http://localhost:8080/"],
  "plugins": []
}
'@
}

function Tema07 {
    Write-Utf8File "docs/sesiones/tema-07-pruebas-funcionales-selenium-webdriver.md" @'
# Tema 07 - Pruebas funcionales con Selenium WebDriver: Driver y Cross Browser

**Objetivo:** configurar Selenium WebDriver para ejecutar pruebas funcionales en Chrome, Firefox y Edge.

## 1. Dependencia Maven sugerida

```xml
<dependency>
    <groupId>org.seleniumhq.selenium</groupId>
    <artifactId>selenium-java</artifactId>
    <version>4.29.0</version>
    <scope>test</scope>
</dependency>
```

Selenium 4 incorpora Selenium Manager, que localiza o descarga automaticamente el driver compatible con el navegador instalado.

## 2. Configuracion Cross Browser

El archivo `src/test/resources/selenium/cross-browser.properties` define:

- navegadores habilitados: `chrome,firefox,edge`
- URL base de biblio-iv
- modo headless
- tiempo maximo de espera

## 3. Estrategia de ejecucion

| Navegador | Clase WebDriver | Driver |
|---|---|---|
| Chrome | `ChromeDriver` | chromedriver / Selenium Manager |
| Firefox | `FirefoxDriver` | geckodriver / Selenium Manager |
| Edge | `EdgeDriver` | msedgedriver / Selenium Manager |

## 4. Ejemplo de prueba Cross Browser

El codigo de ejemplo se encuentra en `docs/sesiones/codigo/Tema07PruebasCrossBrowserTest.java`.
Cada prueba abre el navegador, navega a la URL base, maximiza la ventana, verifica el titulo de la pagina y cierra el driver en `@AfterEach`.

## 5. Buenas practicas

- Crear y cerrar el driver dentro de cada prueba o en `@AfterEach`.
- No versionar binarios de drivers en el repositorio si se usa Selenium Manager.
- Parametrizar navegador y URL para reutilizar la suite en local y CI.
- Ejecutar primero en modo visible y luego en headless.
'@

    Write-Utf8File "src/test/resources/selenium/cross-browser.properties" @'
# Configuracion de pruebas Cross Browser - biblio-iv
browsers=chrome,firefox,edge
base.url=http://localhost:8080/
headless=false
timeout.seconds=10
implicit.wait.seconds=5
'@

    Write-Utf8File "docs/sesiones/codigo/Tema07PruebasCrossBrowserTest.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ejemplo de configuracion Cross Browser para biblio-iv.
 * Requiere Selenium Java en el pom y la aplicacion iniciada en localhost:8080.
 */
class Tema07PruebasCrossBrowserTest {

    private static final String BASE_URL = "http://localhost:8080/";
    private WebDriver driver;

    private WebDriver crearDriver(String navegador, boolean headless) {
        switch (navegador.toLowerCase()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) chromeOptions.addArguments("--headless=new");
                return new ChromeDriver(chromeOptions);
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("-headless");
                return new FirefoxDriver(firefoxOptions);
            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless=new");
                return new EdgeDriver(edgeOptions);
            default:
                throw new IllegalArgumentException("Navegador no soportado: " + navegador);
        }
    }

    private void verificarTituloEn(String navegador) {
        driver = crearDriver(navegador, false);
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
        driver.get(BASE_URL);
        assertTrue(driver.getTitle().contains("BiblioTech"),
                "El titulo debe contener BiblioTech en " + navegador);
    }

    @Test
    @DisplayName("Cross browser - Chrome")
    void abrirBiblioTechEnChrome() {
        verificarTituloEn("chrome");
    }

    @Test
    @DisplayName("Cross browser - Firefox")
    void abrirBiblioTechEnFirefox() {
        verificarTituloEn("firefox");
    }

    @Test
    @DisplayName("Cross browser - Edge")
    void abrirBiblioTechEnEdge() {
        verificarTituloEn("edge");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
'@
}

function Tema08 {
    Write-Utf8File "docs/sesiones/tema-08-manejo-elementos-selenium-webdriver.md" @'
# Tema 08 - Manejo de elementos con Selenium WebDriver: localizadores tradicionales

**Objetivo:** ubicar elementos del DOM de biblio-iv con estrategias tradicionales y selectores CSS/XPath estables.

## 1. Estrategias de localizacion

| Estrategia | Selenium | Ejemplo en biblio-iv |
|---|---|---|
| ID | `By.id` | `By.id("buscar")` |
| Name | `By.name` | `By.name("q")` en formularios |
| Clase | `By.className` | `By.className("tarjeta")` |
| Etiqueta | `By.tagName` | `By.tagName("button")` |
| Texto de enlace | `By.linkText` | `By.linkText("API libros")` |
| Texto parcial | `By.partialLinkText` | `By.partialLinkText("libros")` |
| CSS Selector | `By.cssSelector` | `By.cssSelector("#grid-sesiones .tarjeta")` |
| XPath relativo | `By.xpath` | `By.xpath("//h3[contains(.,'Selenium WebDriver')]")` |

## 2. Mapa de localizadores de la interfaz

| Elemento | Localizador recomendado |
|---|---|
| Campo de busqueda | `#buscar` |
| Titulo de seccion | `#titulo-sesiones` |
| Contenedor de tarjetas | `#grid-sesiones` |
| Tarjeta por numero | `.tarjeta[data-numero='10']` |
| Modal de detalle | `#modal-fondo.abierto #modal` |
| Boton cerrar modal | `#modal-cerrar` |
| Enlace API libros | `header.nav a[href='/libros']` |

## 3. Criterios para elegir localizadores

1. Preferir `id` cuando sea unico y estable.
2. Usar CSS para estructuras simples y rapidas.
3. Reservar XPath para relaciones o textos que CSS no cubre.
4. Evitar XPath absolutos (`/html/body/...`) y clases generadas.
5. Validar el localizador en DevTools antes de llevarlo al codigo.

## 4. Codigo de ejemplo

Ver `docs/sesiones/codigo/Tema08LocalizadoresTradicionalesTest.java`.
'@

    Write-Utf8File "docs/sesiones/codigo/Tema08LocalizadoresTradicionalesTest.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema08LocalizadoresTradicionalesTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("http://localhost:8080/");
    }

    @Test
    @DisplayName("Localiza el campo de busqueda por ID")
    void localizarCampoBusquedaPorId() {
        WebElement buscar = driver.findElement(By.id("buscar"));
        assertTrue(buscar.isDisplayed());
        assertEquals("search", buscar.getDomAttribute("type"));
    }

    @Test
    @DisplayName("Localiza las 16 tarjetas con CSS y clase")
    void localizarTarjetasConCssYClase() {
        List<WebElement> tarjetas = driver.findElements(By.cssSelector("#grid-sesiones .tarjeta"));
        assertEquals(16, tarjetas.size());
        assertEquals("10", tarjetas.get(9).getDomAttribute("data-numero"));
    }

    @Test
    @DisplayName("Localiza el enlace de API libros por CSS")
    void localizarEnlaceApiLibros() {
        WebElement enlace = driver.findElement(By.cssSelector("header.nav a[href='/libros']"));
        assertEquals("API libros", enlace.getText().trim());
    }

    @Test
    @DisplayName("Localiza una tarjeta por XPath relativo usando su titulo")
    void localizarTarjetaPorXPathRelativo() {
        WebElement titulo = driver.findElement(
                By.xpath("//button[contains(@class,'tarjeta')][.//h3[contains(.,'Localizadores relativos')]]"));
        assertTrue(titulo.isDisplayed());
    }
}
'@
}

function Tema09 {
    Write-Utf8File "docs/sesiones/tema-09-interacciones-elementos-web.md" @'
# Tema 09 - Interacciones con elementos web

**Objetivo:** automatizar acciones sobre el DOM: hacer clic, escribir, limpiar, seleccionar y leer estado.

## 1. Acciones principales

| Accion | Metodo Selenium | Ejemplo |
|---|---|---|
| Escribir texto | `sendKeys` | Buscar "Selenium" en `#buscar` |
| Limpiar campo | `clear` | Vaciar el buscador antes de escribir |
| Hacer clic | `click` | Abrir una tarjeta de sesion |
| Seleccionar opcion | `Select.selectByVisibleText` | Elegir una categoria |
| Leer texto | `getText` | Obtener el titulo del modal |
| Leer atributo | `getDomAttribute` | Leer `data-numero` de una tarjeta |
| Estado | `isDisplayed`, `isEnabled`, `isSelected` | Validar visibilidad y estado |

## 2. Escenario funcional de biblio-iv

1. Escribir "selenium" en `#buscar`.
2. Verificar que la grilla se filtra y muestra solo sesiones relacionadas.
3. Limpiar el campo y verificar que vuelven las 16 tarjetas.
4. Hacer clic en la tarjeta 10 y verificar el titulo del modal.
5. Cerrar el modal con el boton `#modal-cerrar`.

## 3. Formulario de practica

El archivo `docs/sesiones/codigo/tema09-formulario-practica.html` contiene un formulario con inputs, select, radio, checkbox y boton para practicar interacciones sin depender de la aplicacion.

## 4. Codigo de ejemplo

Ver `docs/sesiones/codigo/Tema09InteraccionesWebTest.java`.
'@

    Write-Utf8File "docs/sesiones/codigo/tema09-formulario-practica.html" @'
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Formulario de practica - Tema 09</title>
</head>
<body>
  <h1>Registro de prestamo</h1>
  <form id="formulario-prestamo">
    <label for="nombre">Nombre del estudiante</label>
    <input id="nombre" name="nombre" type="text" placeholder="Ej. Ana Torres">

    <label for="libro">Libro</label>
    <select id="libro" name="libro">
      <option value="">Seleccione un libro</option>
      <option value="java">Java desde cero</option>
      <option value="spring">Spring Boot basico</option>
      <option value="testing">Testing de Software</option>
    </select>

    <label><input type="radio" name="turno" value="manana"> Manana</label>
    <label><input type="radio" name="turno" value="tarde"> Tarde</label>
    <label><input type="checkbox" id="acepto" name="acepto"> Acepto las condiciones</label>

    <button id="btn-registrar" type="submit">Registrar prestamo</button>
  </form>
  <p id="resultado" role="status"></p>
  <script>
    document.getElementById("formulario-prestamo").addEventListener("submit", function (e) {
      e.preventDefault();
      const nombre = document.getElementById("nombre").value;
      const libro = document.getElementById("libro").value;
      document.getElementById("resultado").textContent = nombre && libro
        ? "Prestamo registrado para " + nombre + " (" + libro + ")"
        : "Complete los datos requeridos";
    });
  </script>
</body>
</html>
'@

    Write-Utf8File "docs/sesiones/codigo/Tema09InteraccionesWebTest.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema09InteraccionesWebTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("http://localhost:8080/");
    }

    @Test
    @DisplayName("Filtra sesiones escribiendo en el buscador y limpia el campo")
    void escribirBuscarYLimpiar() {
        WebElement buscar = driver.findElement(By.id("buscar"));
        buscar.sendKeys("selenium");
        assertEquals("selenium", buscar.getDomProperty("value"));
        List<WebElement> filtradas = driver.findElements(By.cssSelector("#grid-sesiones .tarjeta"));
        assertTrue(filtradas.size() >= 1 && filtradas.size() < 16);

        buscar.clear();
        buscar.sendKeys("junit");
        buscar.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        assertEquals(16, driver.findElements(By.cssSelector("#grid-sesiones .tarjeta")).size());
    }

    @Test
    @DisplayName("Hace clic en una tarjeta y cierra el modal")
    void hacerClicAbrirYCerrarModal() {
        WebElement tarjeta10 = driver.findElement(By.cssSelector(".tarjeta[data-numero='10']"));
        tarjeta10.click();

        WebElement modal = driver.findElement(By.cssSelector("#modal-fondo.abierto #modal"));
        assertTrue(modal.isDisplayed());
        assertTrue(driver.findElement(By.id("modal-titulo")).getText().contains("Localizadores relativos"));

        driver.findElement(By.id("modal-cerrar")).click();
        assertTrue(driver.findElements(By.cssSelector("#modal-fondo.abierto")).isEmpty());
    }

    @Test
    @DisplayName("Selecciona opciones y envia el formulario de practica")
    void seleccionarYEnviarFormulario() {
        String ruta = System.getProperty("user.dir") + "/docs/sesiones/codigo/tema09-formulario-practica.html";
        driver.get("file:///" + ruta.replace("\\", "/"));

        WebElement nombre = driver.findElement(By.id("nombre"));
        nombre.sendKeys("Ana Torres");

        Select libro = new Select(driver.findElement(By.id("libro")));
        libro.selectByValue("testing");
        assertEquals("Testing de Software", libro.getFirstSelectedOption().getText());

        driver.findElement(By.cssSelector("input[name='turno'][value='tarde']")).click();
        driver.findElement(By.id("acepto")).click();
        assertTrue(driver.findElement(By.id("acepto")).isSelected());

        driver.findElement(By.id("btn-registrar")).submit();
        assertTrue(driver.findElement(By.id("resultado")).getText().contains("Ana Torres"));
    }
}
'@
}

function Tema10 {
    Write-Utf8File "docs/sesiones/tema-10-localizadores-avanzados-selenium.md" @'
# Tema 10 - Localizadores avanzados: relativos y Select

**Objetivo:** aplicar localizadores relativos de Selenium 4 y la clase `Select` para componentes desplegables.

## 1. Localizadores relativos

Selenium 4 permite ubicar un elemento a partir de la posicion de otro usando `RelativeLocator`:

| Metodo | Relacion | Ejemplo |
|---|---|---|
| `above` | Encima de | Boton encima de una fila |
| `below` | Debajo de | Mensaje debajo de un input |
| `toLeftOf` | A la izquierda de | Etiqueta a la izquierda de un campo |
| `toRightOf` | A la derecha de | Boton a la derecha de un campo |
| `near` | Cerca (50 px por defecto) | Ayuda junto a un campo |
| `with(By).near(WebElement)` | Relativo a elemento | Combinacion de proximidad |

```java
WebElement guardar = driver.findElement(
    RelativeLocator.with(By.tagName("button")).toRightOf(By.id("nombre")));
```

## 2. Clase Select

```java
Select libro = new Select(driver.findElement(By.id("libro")));
libro.selectByVisibleText("Testing de Software");
libro.selectByValue("testing");
libro.selectByIndex(1);
List<WebElement> opciones = libro.getOptions();
```

## 3. Escenario practico

El fixture `docs/sesiones/codigo/tema10-ubicacion-relativa.html` contiene una grilla con etiquetas y campos para probar `above`, `below`, `toLeftOf`, `toRightOf` y `near`, ademas de un `select` de carreras.

## 4. Codigo de ejemplo

Ver `docs/sesiones/codigo/Tema10LocalizadoresRelativosTest.java`.
'@

    Write-Utf8File "docs/sesiones/codigo/tema10-ubicacion-relativa.html" @'
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Localizadores relativos - Tema 10</title>
</head>
<body>
  <h1>Ficha de estudiante</h1>
  <div id="ficha" style="display:grid;grid-template-columns:150px 200px;gap:10px;padding:20px">
    <label for="codigo">Codigo</label>
    <input id="codigo" name="codigo" type="text">

    <label for="apellidos">Apellidos</label>
    <input id="apellidos" name="apellidos" type="text">

    <span id="ayuda-carrera">Seleccione su carrera</span>
    <select id="carrera" name="carrera">
      <option value="">Seleccione</option>
      <option value="dsi">Desarrollo de Sistemas de Informacion</option>
      <option value="cont">Contabilidad</option>
      <option value="enfer">Enfermeria</option>
    </select>

    <span id="estado">Activo</span>
    <button id="guardar" type="button">Guardar estudiante</button>
  </div>
  <button id="cancelar" type="button">Cancelar</button>
</body>
</html>
'@

    Write-Utf8File "docs/sesiones/codigo/Tema10LocalizadoresRelativosTest.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.locators.RelativeLocator;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema10LocalizadoresRelativosTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        String ruta = System.getProperty("user.dir") + "/docs/sesiones/codigo/tema10-ubicacion-relativa.html";
        driver.get("file:///" + ruta.replace("\\", "/"));
    }

    @Test
    @DisplayName("Localiza el input a la derecha de la etiqueta Apellidos")
    void localizarInputALaDerechaDeEtiqueta() {
        WebElement etiqueta = driver.findElement(By.xpath("//label[text()='Apellidos']"));
        WebElement input = driver.findElement(
                RelativeLocator.with(By.tagName("input")).toRightOf(etiqueta));
        assertEquals("apellidos", input.getDomAttribute("name"));
    }

    @Test
    @DisplayName("Localiza controles arriba y abajo de la ayuda de carrera")
    void localizarElementosArribaYAbajo() {
        WebElement ayuda = driver.findElement(By.id("ayuda-carrera"));
        WebElement apellidos = driver.findElement(
                RelativeLocator.with(By.tagName("input")).above(ayuda));
        WebElement estado = driver.findElement(
                RelativeLocator.with(By.id("estado")).below(ayuda));
        assertEquals("apellidos", apellidos.getDomAttribute("name"));
        assertTrue(estado.isDisplayed());
    }

    @Test
    @DisplayName("Localiza el boton Cancelar debajo de Guardar")
    void localizarBotonDebajoDeOtro() {
        WebElement guardar = driver.findElement(By.id("guardar"));
        WebElement cancelar = driver.findElement(
                RelativeLocator.with(By.tagName("button")).below(guardar));
        assertEquals("cancelar", cancelar.getDomAttribute("id"));
    }

    @Test
    @DisplayName("Selecciona una carrera por texto, valor e indice")
    void seleccionarCarreraConSelect() {
        Select carrera = new Select(driver.findElement(By.id("carrera")));
        carrera.selectByVisibleText("Contabilidad");
        assertEquals("cont", carrera.getFirstSelectedOption().getDomAttribute("value"));

        carrera.selectByValue("enfer");
        assertEquals("Enfermeria", carrera.getFirstSelectedOption().getText());

        carrera.selectByIndex(1);
        assertEquals("dsi", carrera.getFirstSelectedOption().getDomAttribute("value"));

        List<WebElement> opciones = carrera.getOptions();
        assertEquals(4, opciones.size());
        assertTrue(carrera.isMultiple() == false);
    }
}
'@
}

function Tema11 {
    Write-Utf8File "docs/sesiones/tema-11-sincronizacion-esperas-selenium.md" @'
# Tema 11 - Sincronizacion: esperas implicitas, explicitas y fluidas

**Objetivo:** sincronizar las pruebas para evitar fallos intermitentes cuando los elementos tardan en aparecer.

## 1. Tipos de espera

| Tipo | Como se configura | Alcance | Cuando usarla |
|---|---|---|---|
| Implicita | `driver.manage().timeouts().implicitlyWait(...)` | Todos los `findElement` | Espera global base |
| Explicita | `WebDriverWait` + `ExpectedConditions` | Un elemento o condicion | Elementos dinamicos |
| Fluida | `FluentWait` | Una condicion con polling e ignored exceptions | Reintentos personalizados |

## 2. Reglas practicas

- No mezclar espera implicita y explicita de forma arbitraria.
- Preferir esperas explicitas sobre `Thread.sleep`.
- Esperar a una condicion concreta: visible, clickeable, texto presente.
- Configurar un timeout razonable y un mensaje de error claro.

## 3. Ejemplos de condiciones

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
WebElement titulo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("titulo-sesiones")));
wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".tarjeta[data-numero='1']")));
wait.until(ExpectedConditions.textToBe(By.id("titulo-sesiones"), "Ruta de aprendizaje"));
```

## 4. Espera fluida

```java
FluentWait<WebDriver> fluent = new FluentWait<>(driver)
    .withTimeout(Duration.ofSeconds(10))
    .pollingEvery(Duration.ofMillis(300))
    .ignoring(NoSuchElementException.class);
```

## 5. Codigo de ejemplo

Ver `docs/sesiones/codigo/Tema11EsperasSeleniumTest.java`.
'@

    Write-Utf8File "docs/sesiones/codigo/Tema11EsperasSeleniumTest.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema11EsperasSeleniumTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        driver.get("http://localhost:8080/");
    }

    @Test
    @DisplayName("Espera explicita: titulo visible y clickeable")
    void esperaExplicitaDeTituloYTarjeta() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement titulo = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("titulo-sesiones")));
        assertEquals("Ruta de aprendizaje", titulo.getText());

        WebElement tarjeta = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector(".tarjeta[data-numero='1']")));
        tarjeta.click();

        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#modal-fondo.abierto #modal")));
        assertTrue(modal.isDisplayed());
    }

    @Test
    @DisplayName("Espera fluida: espera el modal con polling e ignorando NoSuchElementException")
    void esperaFluidaConPolling() {
        driver.findElement(By.cssSelector(".tarjeta[data-numero='5']")).click();

        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(NoSuchElementException.class);

        Function<WebDriver, WebElement> modalVisible = d -> {
            WebElement modal = d.findElement(By.cssSelector("#modal-fondo.abierto #modal"));
            return modal.isDisplayed() ? modal : null;
        };

        WebElement modal = fluentWait.until(modalVisible);
        assertTrue(modal.getText().contains("Newman"));
    }

    @Test
    @DisplayName("Espera explicita de texto tras filtrar sesiones")
    void esperaDeTextoTrasFiltrar() {
        driver.findElement(By.id("buscar")).sendKeys("TestNG");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        boolean visible = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".tarjeta[data-numero='14']"))).isDisplayed();
        assertTrue(visible);
    }
}
'@
}

function Tema12 {
    Write-Utf8File "docs/sesiones/tema-12-manejo-excepciones-selenium.md" @'
# Tema 12 - Manejo de excepciones en Selenium

**Objetivo:** diagnosticar y tratar las excepciones mas frecuentes para construir pruebas resilientes y con evidencia.

## 1. Excepciones comunes

| Excepcion | Causa habitual | Estrategia |
|---|---|---|
| `NoSuchElementException` | El elemento no existe o cambio el DOM | Espera explicita y localizador estable |
| `TimeoutException` | La condicion no se cumplio en el tiempo | Revisar flujo, ampliar espera o corregir condicion |
| `ElementNotInteractableException` | Elemento oculto, cubierto o deshabilitado | Esperar visibilidad/clickeabilidad y hacer scroll |
| `StaleElementReferenceException` | El DOM se recargo y la referencia quedo obsoleta | Re-localizar el elemento y reintentar |
| `NoSuchWindowException` | La ventana fue cerrada o el handle no existe | Cambiar correctamente de ventana |

## 2. Buenas practicas

- Capturar pantalla y logs cuando una prueba falla.
- Usar esperas antes de interactuar; no envolver todo en `try/catch` vacios.
- Reintentar solo operaciones idempotentes y con limite de intentos.
- Incluir contexto en el mensaje: localizador, URL y accion realizada.

## 3. Patron de reintento para elemento obsoleto

```java
for (int intento = 1; intento <= 3; intento++) {
    try {
        driver.findElement(By.id("buscar")).sendKeys("selenium");
        break;
    } catch (StaleElementReferenceException e) {
        if (intento == 3) throw e;
    }
}
```

## 4. Codigo de ejemplo

Ver `docs/sesiones/codigo/Tema12ExcepcionesSeleniumTest.java`.
'@

    Write-Utf8File "docs/sesiones/codigo/Tema12ExcepcionesSeleniumTest.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class Tema12ExcepcionesSeleniumTest {

    private WebDriver driver;
    private Path carpetaEvidencias;

    @BeforeEach
    void setUp() throws IOException {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("http://localhost:8080/");
        carpetaEvidencias = Path.of("target", "evidencias");
        Files.createDirectories(carpetaEvidencias);
    }

    @Test
    @DisplayName("NoSuchElementException: detecta un localizador inexistente")
    void capturarNoSuchElementException() {
        try {
            driver.findElement(By.id("elemento-que-no-existe"));
            fail("Se esperaba NoSuchElementException");
        } catch (NoSuchElementException e) {
            assertTrue(e.getMessage().contains("elemento-que-no-existe"));
        }
    }

    @Test
    @DisplayName("TimeoutException: espera un elemento ausente y captura evidencia")
    void capturarTimeoutExceptionConEvidencia() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(2));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("modal-inexistente")));
            fail("Se esperaba TimeoutException");
        } catch (TimeoutException e) {
            guardarEvidencia("timeout-modal-inexistente");
        }
    }

    @Test
    @DisplayName("ElementNotInteractableException: intenta escribir en un campo oculto")
    void capturarElementNotInteractableException() {
        WebElement oculto = driver.findElement(By.id("modal-fondo"));
        try {
            oculto.sendKeys("texto");
            fail("Se esperaba ElementNotInteractableException");
        } catch (ElementNotInteractableException e) {
            assertFalse(oculto.isDisplayed());
        }
    }

    @Test
    @DisplayName("StaleElementReferenceException: re-localiza el elemento tras refrescar")
    void reintentarElementoObsoleto() {
        WebElement tarjeta = driver.findElement(By.cssSelector(".tarjeta[data-numero='1']"));
        driver.navigate().refresh();

        boolean recuperado = false;
        for (int intento = 1; intento <= 3; intento++) {
            try {
                tarjeta.click();
                recuperado = true;
                break;
            } catch (StaleElementReferenceException e) {
                tarjeta = driver.findElement(By.cssSelector(".tarjeta[data-numero='1']"));
            }
        }
        assertTrue(recuperado, "La tarjeta debio re-localizarse tras el refresh");
    }

    private void guardarEvidencia(String nombre) {
        try {
            byte[] captura = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);
            Path archivo = carpetaEvidencias.resolve(nombre + ".png");
            Files.write(archivo, captura);
            assertNotNull(archivo);
        } catch (IOException io) {
            throw new RuntimeException("No se pudo guardar la evidencia", io);
        }
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
'@
}

function Tema13 {
    Write-Utf8File "docs/sesiones/tema-13-patrones-diseno-pom.md" @'
# Tema 13 - Patron de diseno Page Object Model (POM)

**Objetivo:** separar localizadores, acciones de pagina y aserciones de prueba para lograr una suite mantenible.

## 1. Estructura del patron

```text
docs/sesiones/codigo/pom/
  BasePage.java            -> driver, espera explicita y utilidades comunes
  PanelSesionesPage.java   -> pagina principal del silabo
  SesionDetallePage.java   -> modal de detalle de una sesion
  Tema13PageObjectTest.java -> prueba que usa los Page Objects
```

## 2. Responsabilidades

| Capa | Responsabilidad |
|---|---|
| Page Object | Localizadores y metodos que representan acciones del usuario |
| Test | Define el escenario, usa los Page Objects y realiza las aserciones |
| BasePage | Centraliza WebDriver, WebDriverWait y PageFactory |

## 3. Ventajas

- Un cambio de UI se corrige en un solo Page Object.
- Las pruebas se leen como lenguaje de negocio.
- Se evita duplicar localizadores entre pruebas.
- Facilita reutilizar paginas en distintos navegadores.

## 4. Ejemplo de uso

```java
PanelSesionesPage panel = new PanelSesionesPage(driver);
panel.buscar("Selenium");
SesionDetallePage detalle = panel.abrirSesion(10);
assertEquals("Sesion 10 · Localizadores relativos y Select", detalle.titulo());
detalle.cerrar();
```

## 5. Buenas practicas

- No incluir aserciones dentro de los Page Objects.
- Exponer metodos con intencion de usuario: `buscar`, `abrirSesion`, `cerrar`.
- Usar `@FindBy` o localizadores privados con metodos publicos.
- Mantener los Page Objects libres de datos de prueba especificos.
'@

    Write-Utf8File "docs/sesiones/codigo/pom/BasePage.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium.pom;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    protected WebElement esperarVisible(WebElement elemento) {
        return wait.until(ExpectedConditions.visibilityOf(elemento));
    }

    protected WebElement esperarClickeable(WebElement elemento) {
        return wait.until(ExpectedConditions.elementToBeClickable(elemento));
    }
}
'@

    Write-Utf8File "docs/sesiones/codigo/pom/PanelSesionesPage.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium.pom;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class PanelSesionesPage extends BasePage {

    @FindBy(id = "titulo-sesiones")
    private WebElement tituloSeccion;

    @FindBy(id = "buscar")
    private WebElement campoBusqueda;

    @FindBy(css = "#grid-sesiones .tarjeta")
    private List<WebElement> tarjetas;

    @FindBy(id = "metrica-leidas")
    private WebElement metricaLeidas;

    public PanelSesionesPage(WebDriver driver) {
        super(driver);
    }

    public String tituloSeccion() {
        return esperarVisible(tituloSeccion).getText();
    }

    public PanelSesionesPage buscar(String texto) {
        WebElement campo = esperarVisible(campoBusqueda);
        campo.clear();
        campo.sendKeys(texto);
        return this;
    }

    public int cantidadTarjetas() {
        return tarjetas.size();
    }

    public SesionDetallePage abrirSesion(int numero) {
        for (WebElement tarjeta : tarjetas) {
            if (String.valueOf(numero).equals(tarjeta.getDomAttribute("data-numero"))) {
                esperarClickeable(tarjeta).click();
                return new SesionDetallePage(driver);
            }
        }
        throw new IllegalStateException("No se encontro la tarjeta de la sesion " + numero);
    }

    public String metricaLeidas() {
        return esperarVisible(metricaLeidas).getText();
    }
}
'@

    Write-Utf8File "docs/sesiones/codigo/pom/SesionDetallePage.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium.pom;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class SesionDetallePage extends BasePage {

    @FindBy(id = "modal-titulo")
    private WebElement tituloModal;

    @FindBy(id = "modal-temas")
    private WebElement listaTemas;

    @FindBy(id = "modal-cerrar")
    private WebElement botonCerrar;

    public SesionDetallePage(WebDriver driver) {
        super(driver);
    }

    public String titulo() {
        return esperarVisible(tituloModal).getText();
    }

    public String temas() {
        return esperarVisible(listaTemas).getText();
    }

    public void cerrar() {
        esperarClickeable(botonCerrar).click();
    }
}
'@

    Write-Utf8File "docs/sesiones/codigo/pom/Tema13PageObjectTest.java" @'
package pe.edu.iesptecnojuliaca.biblio.selenium.pom;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema13PageObjectTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("http://localhost:8080/");
    }

    @Test
    @DisplayName("Abre y cierra el detalle de la sesion 10 usando Page Objects")
    void abrirDetalleSesionConPageObject() {
        PanelSesionesPage panel = new PanelSesionesPage(driver);
        assertEquals("Ruta de aprendizaje", panel.tituloSeccion());
        assertEquals(16, panel.cantidadTarjetas());

        SesionDetallePage detalle = panel.abrirSesion(10);
        assertTrue(detalle.titulo().contains("Localizadores relativos"));
        assertTrue(detalle.temas().contains("Select"));

        detalle.cerrar();
        assertTrue(driver.findElements(By.id("modal")).stream().noneMatch(e -> e.isDisplayed()));
    }

    @Test
    @DisplayName("Filtra sesiones desde el Page Object del panel")
    void filtrarSesionesConPageObject() {
        PanelSesionesPage panel = new PanelSesionesPage(driver);
        panel.buscar("TestNG");
        assertEquals(1, panel.cantidadTarjetas());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
'@
}

function Tema14 {
    Write-Utf8File "docs/sesiones/tema-14-ciclo-vida-pruebas-testng.md" @'
# Tema 14 - Ciclo de vida de pruebas con TestNG y DataProvider

**Objetivo:** organizar la suite con TestNG, comprender sus anotaciones y ejecutar pruebas parametrizadas con DataProvider.

## 1. Dependencia Maven sugerida

```xml
<dependency>
    <groupId>org.testng</groupId>
    <artifactId>testng</artifactId>
    <version>7.11.0</version>
    <scope>test</scope>
</dependency>
```

## 2. Ciclo de vida

| Anotacion | Momento de ejecucion |
|---|---|
| `@BeforeSuite` | Una vez antes de toda la suite |
| `@BeforeTest` | Antes de cada bloque `<test>` |
| `@BeforeClass` | Una vez antes de la primera prueba de la clase |
| `@BeforeMethod` | Antes de cada metodo `@Test` |
| `@Test` | Ejecuta la prueba |
| `@AfterMethod` | Despues de cada metodo `@Test` |
| `@AfterClass` | Una vez despues de todas las pruebas de la clase |
| `@AfterSuite` | Una vez al finalizar la suite |

## 3. DataProvider

`@DataProvider` permite inyectar filas de datos en un metodo `@Test`:

```java
@DataProvider(name = "prestamos")
public Object[][] datosPrestamo() {
    return new Object[][] {
        { 0, true, 0, false },
        { 1, false, 0, false },
        { 1, true, 2, true }
    };
}
```

## 4. Suite XML

El archivo `docs/sesiones/codigo/testng-tema14.xml` define la suite con grupos y parametros. Se ejecuta con:

```powershell
.\mvnw.cmd test -Dtest=Tema14CicloVidaTestNGTest
```

o mediante el plugin de TestNG segun la configuracion del proyecto.

## 5. Codigo de ejemplo

Ver `docs/sesiones/codigo/Tema14CicloVidaTestNGTest.java`.
'@

    Write-Utf8File "docs/sesiones/codigo/Tema14CicloVidaTestNGTest.java" @'
package pe.edu.iesptecnojuliaca.biblio.testng;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;
import pe.edu.iesptecnojuliaca.biblio.service.PrestamoService;

import java.util.ArrayList;
import java.util.List;

public class Tema14CicloVidaTestNGTest {

    private PrestamoService prestamoService;
    private List<String> bitacora;

    @BeforeClass(alwaysRun = true)
    public void antesDeLaClase() {
        prestamoService = new PrestamoService(new EstudianteRepository());
        bitacora = new ArrayList<>();
        bitacora.add("BeforeClass");
    }

    @BeforeMethod(alwaysRun = true)
    public void antesDeCadaPrueba() {
        bitacora.add("BeforeMethod");
    }

    @DataProvider(name = "escenariosPrestamo")
    public Object[][] escenariosPrestamo() {
        return new Object[][] {
                { "Sin stock", 0, true, 0, false },
                { "Lector inactivo", 2, false, 0, false },
                { "Limite alcanzado", 2, true, 3, false },
                { "Prestamo valido", 1, true, 2, true }
        };
    }

    @Test(dataProvider = "escenariosPrestamo", groups = { "prestamos", "regresion" })
    public void evaluarPrestamoSegunEscenario(String escenario, int stock,
                                               boolean activo, int prestamosActivos,
                                               boolean esperado) {
        boolean resultado = prestamoService.puedePrestar(stock, activo, prestamosActivos);
        Assert.assertEquals(resultado, esperado,
                "Escenario fallido: " + escenario);
    }

    @Test(groups = { "catalogo" }, dependsOnMethods = { "evaluarPrestamoSegunEscenario" })
    public void catalogoDisponible() {
        Assert.assertEquals(prestamoService.puedePrestar(1, true, 0), true);
    }

    @AfterMethod(alwaysRun = true)
    public void despuesDeCadaPrueba() {
        bitacora.add("AfterMethod");
    }

    @AfterClass(alwaysRun = true)
    public void despuesDeLaClase() {
        Assert.assertTrue(bitacora.contains("BeforeClass"));
        Assert.assertTrue(bitacora.contains("BeforeMethod"));
        Assert.assertTrue(bitacora.contains("AfterMethod"));
    }
}
'@

    Write-Utf8File "docs/sesiones/codigo/testng-tema14.xml" @'
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="biblio-iv-tema14" verbose="1" parallel="false">
  <test name="Prestamos y catalogo">
    <groups>
      <run>
        <include name="prestamos"/>
        <include name="regresion"/>
      </run>
    </groups>
    <classes>
      <class name="pe.edu.iesptecnojuliaca.biblio.testng.Tema14CicloVidaTestNGTest"/>
    </classes>
  </test>
</suite>
'@
}

function Tema15 {
    Write-Utf8File "docs/sesiones/tema-15-pruebas-automatizadas-base-datos.md" @'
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
'@

    Write-Utf8File "src/test/resources/sql/tema15-biblio.sql" @'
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
'@

    $pomPath = Join-Path $repoRoot "pom.xml"
    $pom = [System.IO.File]::ReadAllText($pomPath, [System.Text.Encoding]::UTF8)
    if ($pom -notmatch "h2database") {
        $bloqueH2 = "`t`t<dependency>`n" +
                    "`t`t`t<groupId>com.h2database</groupId>`n" +
                    "`t`t`t<artifactId>h2</artifactId>`n" +
                    "`t`t`t<version>2.5.252</version>`n" +
                    "`t`t`t<scope>test</scope>`n" +
                    "`t`t</dependency>`n`t"
        $pom = $pom.Replace("`t</dependencies>", $bloqueH2 + "</dependencies>")
        [System.IO.File]::WriteAllText($pomPath, $pom, (New-Object System.Text.UTF8Encoding($false)))
        Write-Host "    + pom.xml (dependencia H2 de pruebas)"
    } else {
        Write-Host "    = pom.xml ya contiene H2"
    }

    Write-Utf8File "src/test/java/pe/edu/iesptecnojuliaca/biblio/Tema15BaseDatosH2Test.java" @'
package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Tema15BaseDatosH2Test {

    private static final String URL = "jdbc:h2:mem:biblio_tema15;DB_CLOSE_DELAY=-1";
    private static final String USUARIO = "sa";
    private static final String CLAVE = "";

    private Connection conexion;

    @BeforeEach
    void setUp() throws SQLException {
        conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
        try (Statement st = conexion.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("CREATE TABLE libros (" +
                    "id INT PRIMARY KEY, " +
                    "titulo VARCHAR(120) NOT NULL, " +
                    "autor VARCHAR(100) NOT NULL, " +
                    "categoria VARCHAR(80), " +
                    "anio INT, " +
                    "stock INT NOT NULL DEFAULT 0)");
            st.execute("CREATE TABLE estudiantes (" +
                    "id INT PRIMARY KEY, " +
                    "nombre VARCHAR(100) NOT NULL, " +
                    "activo BOOLEAN NOT NULL DEFAULT TRUE)");
            st.execute("CREATE TABLE prestamos (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "id_estudiante INT NOT NULL, " +
                    "id_libro INT NOT NULL, " +
                    "fecha DATE DEFAULT CURRENT_DATE)");
            st.execute("INSERT INTO libros VALUES " +
                    "(1, 'Java desde cero', 'Carlos Perez', 'Programacion', 2026, 2), " +
                    "(2, 'Spring Boot basico', 'Ana Torres', 'Desarrollo Web', 2025, 1), " +
                    "(3, 'Testing de Software', 'Luis Ramos', 'Pruebas de Software', 2024, 0)");
            st.execute("INSERT INTO estudiantes VALUES (1, 'Ana Torres', TRUE), (2, 'Luis Ramos', FALSE)");
            st.execute("INSERT INTO prestamos (id_estudiante, id_libro) VALUES (1, 1)");
        }
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (conexion != null) {
            conexion.close();
        }
    }

    @Test
    @DisplayName("BD-01: la conexion H2 en memoria esta activa")
    void conexionH2Activa() throws SQLException {
        assertTrue(conexion.isValid(2));
        assertFalse(conexion.isClosed());
    }

    @Test
    @DisplayName("BD-02: el catalogo contiene tres libros registrados")
    void catalogoConTresLibros() throws SQLException {
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM libros")) {
            assertTrue(rs.next());
            assertEquals(3, rs.getInt("total"));
        }
    }

    @Test
    @DisplayName("BD-03: solo dos libros tienen stock disponible")
    void librosConStockDisponible() throws SQLException {
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT titulo FROM libros WHERE stock > 0 ORDER BY id")) {
            assertTrue(rs.next());
            assertEquals("Java desde cero", rs.getString("titulo"));
            assertTrue(rs.next());
            assertEquals("Spring Boot basico", rs.getString("titulo"));
            assertFalse(rs.next());
        }
    }

    @Test
    @DisplayName("BD-04: JOIN entre prestamos, estudiantes y libros")
    void consultaPrestamoActivoConJoin() throws SQLException {
        String sql = "SELECT e.nombre, l.titulo " +
                     "FROM prestamos p " +
                     "JOIN estudiantes e ON e.id = p.id_estudiante " +
                     "JOIN libros l ON l.id = p.id_libro " +
                     "WHERE e.activo = TRUE";
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            assertTrue(rs.next());
            assertEquals("Ana Torres", rs.getString("nombre"));
            assertEquals("Java desde cero", rs.getString("titulo"));
        }
    }

    @Test
    @DisplayName("BD-05: actualizar stock al registrar un prestamo")
    void actualizarStockAlPrestar() throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE libros SET stock = stock - 1 WHERE id = ? AND stock > 0")) {
            ps.setInt(1, 2);
            assertEquals(1, ps.executeUpdate());
        }
        try (PreparedStatement ps = conexion.prepareStatement(
                "SELECT stock FROM libros WHERE id = ?")) {
            ps.setInt(1, 2);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt("stock"));
            }
        }
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE libros SET stock = stock - 1 WHERE id = ? AND stock > 0")) {
            ps.setInt(1, 2);
            assertEquals(0, ps.executeUpdate(), "No debe actualizar un libro sin stock");
        }
    }

    @Test
    @DisplayName("BD-06: insertar un libro y consultarlo por ID")
    void insertarLibroYConsultarPorId() throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(
                "INSERT INTO libros (id, titulo, autor, categoria, anio, stock) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, 4);
            ps.setString(2, "Selenium WebDriver");
            ps.setString(3, "Elvis Ponce");
            ps.setString(4, "Automatizacion");
            ps.setInt(5, 2026);
            ps.setInt(6, 3);
            assertEquals(1, ps.executeUpdate());
        }
        try (PreparedStatement ps = conexion.prepareStatement(
                "SELECT titulo, stock FROM libros WHERE id = ?")) {
            ps.setInt(1, 4);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals("Selenium WebDriver", rs.getString("titulo"));
                assertEquals(3, rs.getInt("stock"));
            }
        }
    }
}
'@
}

function Tema16 {
    Write-Utf8File "docs/sesiones/tema-16-proyecto-final-biblio-iv.md" @'
# Tema 16 - Proyecto final biblio-iv

**Objetivo:** integrar en una suite completa las pruebas unitarias, de API, de base de datos y de automatizacion web construidas durante las 16 sesiones.

## 1. Resumen del recorrido

| Sesion | Tema | Evidencia en el repositorio |
|---|---|---|
| 01 | Fundamentos QA/QC | `docs/sesiones/tema-01-fundamentos-qa-qc-testing.md`, CSV de casos |
| 02 | Camino basico / caja blanca | `CaminoBasicoPrestamoTest.java` |
| 03 | JUnit y Arrange-Act-Assert | `JunitArrangeActAssertTest.java` |
| 04 | Postman / API | `postman/biblio-iv.postman_collection.json` |
| 05 | Newman | `postman/biblio-iv.postman_environment.json`, `scripts/ejecutar-newman.ps1` |
| 06 | Selenium IDE | `selenium/tema-06-biblio.side` |
| 07 | WebDriver y Cross Browser | `cross-browser.properties`, ejemplo Cross Browser |
| 08 | Localizadores tradicionales | `Tema08LocalizadoresTradicionalesTest.java` |
| 09 | Interacciones DOM | `Tema09InteraccionesWebTest.java`, formulario HTML |
| 10 | Localizadores relativos y Select | `Tema10LocalizadoresRelativosTest.java`, fixture HTML |
| 11 | Esperas | `Tema11EsperasSeleniumTest.java` |
| 12 | Excepciones Selenium | `Tema12ExcepcionesSeleniumTest.java` |
| 13 | Page Object Model | clases en `docs/sesiones/codigo/pom/` |
| 14 | TestNG y DataProvider | `Tema14CicloVidaTestNGTest.java`, `testng-tema14.xml` |
| 15 | Base de datos H2 | `Tema15BaseDatosH2Test.java`, `tema15-biblio.sql` |
| 16 | Proyecto final | esta guia, matriz de cobertura y suite final |

## 2. Arquitectura de la suite final

```text
Pruebas unitarias (JUnit 5)
  -> Servicios y repositorios (LibroService, PrestamoService, LibroRepository)

Pruebas de integracion de API (Postman + Newman)
  -> /libros, /libros/{id}, /api/prestamos/evaluar

Pruebas de base de datos (JUnit + H2)
  -> esquema, JOIN, stock y operaciones CRUD

Pruebas funcionales web (Selenium IDE / WebDriver / POM / TestNG)
  -> panel del silabo, filtros, modal de detalle y formularios
```

## 3. Comandos de ejecucion

```powershell
# Compilar y ejecutar pruebas JUnit
.\mvnw.cmd test

# Iniciar la aplicacion
.\mvnw.cmd spring-boot:run

# Ejecutar pruebas de API con Newman (aplicacion iniciada)
.\scripts\ejecutar-newman.ps1

# Ejecutar suite final integrada
.\scripts\ejecutar-suite-final.ps1
```

## 4. Checklist de entrega

- [x] Casos de prueba y criterios de aceptacion documentados.
- [x] Analisis de camino basico y cobertura de ramas.
- [x] Pruebas unitarias JUnit con patron AAA.
- [x] Coleccion Postman con aserciones.
- [x] Entorno y script de ejecucion Newman.
- [x] Proyecto Selenium IDE versionado.
- [x] Configuracion Cross Browser.
- [x] Localizadores tradicionales y relativos documentados con ejemplos.
- [x] Interacciones DOM y manejo de Select.
- [x] Esperas implicitas, explicitas y fluidas.
- [x] Manejo de excepciones Selenium con evidencias.
- [x] Page Object Model aplicado al panel del silabo.
- [x] TestNG con ciclo de vida y DataProvider.
- [x] Pruebas de base de datos con H2.
- [x] Suite final y matriz de cobertura.

## 5. Criterios de aceptacion finales

1. `.\mvnw.cmd test` compila y ejecuta las pruebas unitarias y de H2.
2. La coleccion Postman/Newman se ejecuta contra la aplicacion iniciada.
3. La interfaz `http://localhost:8080/` muestra las 16 sesiones del silabo.
4. Los archivos de cada sesion estan versionados en su rama correspondiente.
5. La documentacion permite reproducir cada practica sin depender de la memoria del autor.
'@

    Write-Utf8File "docs/sesiones/tema-16-matriz-cobertura.csv" @'
Sesion,Rama,Tema,Artefacto principal,Tipo,Herramienta
01,tema-01-fundamentos-qa-qc-testing,Fundamentos QA/QC,docs/sesiones/tema-01-fundamentos-qa-qc-testing.md,Documentacion y casos,QA/QC
02,tema-02-diseno-pruebas-unitarias-caja-blanca,Camino basico y caja blanca,src/test/java/pe/edu/iesptecnojuliaca/biblio/CaminoBasicoPrestamoTest.java,Prueba unitaria,JUnit 5
03,tema-03-desarrollo-pruebas-unitarias-junit,JUnit y AAA,src/test/java/pe/edu/iesptecnojuliaca/biblio/JunitArrangeActAssertTest.java,Prueba unitaria,JUnit 5
04,tema-04-diseno-pruebas-integracion-postman,Postman API,postman/biblio-iv.postman_collection.json,Coleccion API,Postman
05,tema-05-automatizacion-integracion-newman,Newman,scripts/ejecutar-newman.ps1,Script de ejecucion,Newman
06,tema-06-automatizacion-funcionales-selenium-ide,Selenium IDE,selenium/tema-06-biblio.side,Prueba funcional grabada,Selenium IDE
07,tema-07-pruebas-funcionales-selenium-webdriver,WebDriver Cross Browser,src/test/resources/selenium/cross-browser.properties,Configuracion,Selenium WebDriver
08,tema-08-manejo-elementos-selenium-webdriver,Localizadores tradicionales,docs/sesiones/codigo/Tema08LocalizadoresTradicionalesTest.java,Codigo de prueba,Selenium WebDriver
09,tema-09-interacciones-elementos-web,Interacciones DOM,docs/sesiones/codigo/Tema09InteraccionesWebTest.java,Codigo de prueba y fixture,Selenium WebDriver
10,tema-10-localizadores-avanzados-selenium,Localizadores relativos y Select,docs/sesiones/codigo/Tema10LocalizadoresRelativosTest.java,Codigo de prueba y fixture,Selenium WebDriver
11,tema-11-sincronizacion-esperas-selenium,Esperas,docs/sesiones/codigo/Tema11EsperasSeleniumTest.java,Codigo de prueba,Selenium WebDriver
12,tema-12-manejo-excepciones-selenium,Excepciones,docs/sesiones/codigo/Tema12ExcepcionesSeleniumTest.java,Codigo de prueba,Selenium WebDriver
13,tema-13-patrones-diseno-pom,Page Object Model,docs/sesiones/codigo/pom/PanelSesionesPage.java,Codigo POM,Selenium WebDriver
14,tema-14-ciclo-vida-pruebas-testng,TestNG y DataProvider,docs/sesiones/codigo/Tema14CicloVidaTestNGTest.java,Codigo de prueba,TestNG
15,tema-15-pruebas-automatizadas-base-datos,Base de datos H2,src/test/java/pe/edu/iesptecnojuliaca/biblio/Tema15BaseDatosH2Test.java,Prueba de integracion,JUnit + H2
16,tema-16-proyecto-final-biblio-iv,Proyecto final,scripts/ejecutar-suite-final.ps1,Suite integrada,Maven + Newman + Selenium
'@

    Write-Utf8File "scripts/ejecutar-suite-final.ps1" @'
param(
    [switch]$EjecutarApi,
    [switch]$EjecutarWeb
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $repoRoot

$resultados = [ordered]@{}

Write-Host "============================================================"
Write-Host " biblio-iv - Suite final de pruebas automatizadas"
Write-Host "============================================================"

Write-Host ""
Write-Host "[1/4] Ejecutando pruebas JUnit y H2 con Maven..."
& .\mvnw.cmd test
$resultados["Maven test"] = if ($LASTEXITCODE -eq 0) { "OK" } else { "FALLO" }

if ($EjecutarApi) {
    Write-Host ""
    Write-Host "[2/4] Ejecutando pruebas de API con Newman..."
    if (Get-Command newman -ErrorAction SilentlyContinue) {
        & .\scripts\ejecutar-newman.ps1
        $resultados["Newman"] = if ($LASTEXITCODE -eq 0) { "OK" } else { "FALLO" }
    } else {
        Write-Warning "Newman no esta instalado; se omite la ejecucion de API."
        $resultados["Newman"] = "OMITIDO"
    }
} else {
    Write-Host ""
    Write-Host "[2/4] Pruebas de API omitidas (usar -EjecutarApi para incluirlas)."
    $resultados["Newman"] = "OMITIDO"
}

if ($EjecutarWeb) {
    Write-Host ""
    Write-Host "[3/4] Pruebas web: revisar y ejecutar los ejemplos de selenium/ y docs/sesiones/codigo/."
    $resultados["Selenium"] = "MANUAL/CONFIGURABLE"
} else {
    Write-Host ""
    Write-Host "[3/4] Pruebas web omitidas (usar -EjecutarWeb para revisar la configuracion)."
    $resultados["Selenium"] = "OMITIDO"
}

Write-Host ""
Write-Host "[4/4] Resumen de ejecucion:"
$resultados.GetEnumerator() | ForEach-Object {
    Write-Host ("  - {0}: {1}" -f $_.Key, $_.Value)
}

$fallos = @($resultados.Values | Where-Object { $_ -eq "FALLO" })
if ($fallos.Count -gt 0) {
    Write-Warning "La suite final termino con fallos."
    exit 1
}

Write-Host "Suite final finalizada correctamente."
exit 0
'@
}

# ============================================================================
# Creacion secuencial y acumulada de las 16 ramas
# ============================================================================

New-TemaBranch $ramas[0]  "docs(tema-01): fundamentos QA/QC y casos de prueba de biblio-iv" { Tema01 }
New-TemaBranch $ramas[1]  "test(tema-02): analisis de camino basico y cobertura de prestamos" { Tema02 }
New-TemaBranch $ramas[2]  "test(tema-03): pruebas unitarias JUnit con patron Arrange-Act-Assert" { Tema03 }
New-TemaBranch $ramas[3]  "docs(tema-04): coleccion Postman de pruebas de integracion API" { Tema04 }
New-TemaBranch $ramas[4]  "feat(tema-05): entorno y script de ejecucion Newman" { Tema05 }
New-TemaBranch $ramas[5]  "feat(tema-06): proyecto Selenium IDE del panel del silabo" { Tema06 }
New-TemaBranch $ramas[6]  "feat(tema-07): configuracion Selenium WebDriver Cross Browser" { Tema07 }
New-TemaBranch $ramas[7]  "feat(tema-08): localizadores tradicionales y selectores DOM" { Tema08 }
New-TemaBranch $ramas[8]  "feat(tema-09): interacciones con elementos web y formularios" { Tema09 }
New-TemaBranch $ramas[9]  "feat(tema-10): localizadores relativos y manejo de Select" { Tema10 }
New-TemaBranch $ramas[10] "feat(tema-11): esperas implicitas, explicitas y fluidas" { Tema11 }
New-TemaBranch $ramas[11] "feat(tema-12): manejo de excepciones y evidencias Selenium" { Tema12 }
New-TemaBranch $ramas[12] "feat(tema-13): Page Object Model para el panel del silabo" { Tema13 }
New-TemaBranch $ramas[13] "feat(tema-14): ciclo de vida TestNG y DataProvider" { Tema14 }
New-TemaBranch $ramas[14] "test(tema-15): pruebas de conectividad y consultas SQL con H2" { Tema15 }
New-TemaBranch $ramas[15] "docs(tema-16): proyecto final y suite integrada de automatizacion" { Tema16 }

Write-Host ""
Write-Host "Proceso completado. Ramas creadas:"
git branch
