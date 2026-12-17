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