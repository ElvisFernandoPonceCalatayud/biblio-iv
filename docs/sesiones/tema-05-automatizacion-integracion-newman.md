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