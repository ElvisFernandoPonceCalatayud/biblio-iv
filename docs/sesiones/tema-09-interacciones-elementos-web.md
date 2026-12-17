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