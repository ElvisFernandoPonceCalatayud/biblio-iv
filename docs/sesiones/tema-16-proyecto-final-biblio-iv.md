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