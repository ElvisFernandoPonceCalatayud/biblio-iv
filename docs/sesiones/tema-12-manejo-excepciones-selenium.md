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