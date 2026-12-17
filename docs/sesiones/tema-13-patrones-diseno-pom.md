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