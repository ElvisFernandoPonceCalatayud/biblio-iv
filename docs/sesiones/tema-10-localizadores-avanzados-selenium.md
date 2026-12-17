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