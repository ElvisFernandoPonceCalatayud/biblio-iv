# Semana 06 — Automatización de Pruebas de Integración (APIs con Postman y Newman)

**Proyecto:** Henvi del Sur — Catálogo y venta de motocicletas (Bajaj Pulsar y Polux)  
**Rama:** `semana-06-automatizacion-api-postman-newman`  
**Fecha:** 2026-12-23

## 1. Artefactos entregados

| Archivo | Descripción |
|---|---|
| `postman/henvi-motos.postman_collection.json` | Colección Postman v2.1 con flujo encadenado y aserciones (`pm.test`) de status code, campos JSON y tiempo de respuesta (< 2000 ms). |
| `postman/henvi-motos.postman_environment.json` | Entorno Postman con `baseUrl=http://localhost:8080` (y variables `motoId`, `codigoMoto` usadas por el flujo). |
| `postman/run-newman.ps1` | Script PowerShell para ejecutar Newman y generar reporte CLI + JSON (y HTMLExtra si el reporter está instalado). |

## 2. Flujo de la colección (encadenado)

| # | Request | Método / Endpoint | Esperado | Aserciones |
|---:|---|---|---:|---|
| 1 | Listar motos | `GET /api/motos` | 200 | Status 200, lista no vacía, campos `id/marca/modelo`, tiempo < 2000 ms |
| 2 | Obtener moto existente | `GET /api/motos/1` | 200 | Status 200, `id=1`, campos `marca/precio`, tiempo < 2000 ms |
| 3 | Obtener moto inexistente | `GET /api/motos/999999` | 404 | Status 404, JSON de error con `status/message/path`, tiempo < 2000 ms |
| 4 | Crear moto válida | `POST /api/motos` | 201 | Status 201, guarda `motoId` y `codigoMoto` (único) en entorno, valida datos, tiempo < 2000 ms |
| 5 | Actualizar moto creada | `PUT /api/motos/{{motoId}}` | 200 | Status 200, precio/stock actualizados, tiempo < 2000 ms |
| 6 | Crear cotización válida | `POST /api/cotizaciones` | 201 | Status 201, verifica `subtotal/igv/total` (IGV 18%): 31000.00 / 5580.00 / 36580.00, tiempo < 2000 ms |
| 7 | Crear cotización inválida | `POST /api/cotizaciones` | 400 | Status 400, JSON de error de validación (DNI inválido), tiempo < 2000 ms |
| 8 | Crear contacto válido | `POST /api/contacto` | 201 | Status 201, campos `id/nombre/correo`, tiempo < 2000 ms |
| 9 | Eliminar moto creada (limpieza) | `DELETE /api/motos/{{motoId}}` | 204 | Status 204, tiempo < 2000 ms (limpia la BD del dato de prueba) |

> Notas: el request 4 genera un `codigo` único (`PM-AUTO-<timestamp>`) para evitar conflictos (409) en ejecuciones repetidas. El request 6 usa la moto creada (precio 15500.00, cantidad 2) para validar el cálculo de IGV 18% en servidor.

## 3. Importación en Postman (GUI)

1. Abrir Postman.
2. **Import** → seleccionar los archivos:
   - `postman/henvi-motos.postman_collection.json`
   - `postman/henvi-motos.postman_environment.json`
3. Seleccionar el entorno **"Henvi Motos Local"** (esquina superior derecha).
4. Verificar la variable `baseUrl` = `http://localhost:8080`.
5. Levantar la aplicación (ver sección 4).
6. Ejecutar la colección completa con **Runner** (Collection Runner) para respetar el orden y el encadenamiento de variables (`motoId`, `codigoMoto`).
   - También se puede ejecutar request por request en orden.

## 4. Levantar la aplicación (pre-requisito)

```powershell
cd C:\proyectos\biblio-iv
.\mvnw.cmd spring-boot:run
```

La API quedará disponible en `http://localhost:8080` (H2 en memoria, seed cargado).

## 5. Ejecución con Newman (CLI)

### Instalación (una vez)
```powershell
npm install -g newman
# Opcional: reporte HTML enriquecido
npm install -g newman-reporter-htmlextra
```

### Ejecución directa
```powershell
newman run postman/henvi-motos.postman_collection.json `
  -e postman/henvi-motos.postman_environment.json `
  --reporters cli,json `
  --reporter-json-export postman/reports/newman-report.json
```

### Ejecución con el script PowerShell (recomendado)
```powershell
.\postman\run-newman.ps1
# o especificando baseUrl
.\postman\run-newman.ps1 -BaseUrl http://localhost:8080
```

El script genera en `postman/reports/`:
- `newman-report-<timestamp>.json` (siempre)
- `newman-report-<timestamp>.html` (solo si `newman-reporter-htmlextra` está instalado)

## 6. Validación realizada en este entorno

- **`node` / `npx` / `newman`: NO instalados** en el entorno de ejecución actual, por lo que **no se pudo ejecutar Newman contra la app en vivo**.
- **Validación sintáctica JSON:** ambos archivos (`henvi-motos.postman_collection.json` y `henvi-motos.postman_environment.json`) fueron validados con `ConvertFrom-Json` (PowerShell) → **OK (JSON válido)**.
- La colección sigue el esquema Postman v2.1 (`https://schema.getpostman.com/json/collection/v2.1.0/collection.json`).

### Resultado de validación sintáctica
```text
OK postman\henvi-motos.postman_collection.json
OK postman\henvi-motos.postman_environment.json
```

> Para obtener el resumen real de ejecución, instalar Node.js + Newman y correr `.\postman\run-newman.ps1` con la aplicación levantada (sección 4). Los reportes se guardarán en `postman/reports/`.
