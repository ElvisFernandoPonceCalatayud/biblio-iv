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