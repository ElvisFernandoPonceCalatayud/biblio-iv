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