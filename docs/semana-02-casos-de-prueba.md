# Semana 02 — Diseño de Casos de Prueba (Caja Negra)

**Proyecto:** Web catálogo y venta de motocicletas — Grupo Henvi del Sur E.I.R.L.  
**Ubicación:** Jr. Enrique Meiggs 105, Juliaca, Puno, Perú  
**Rama:** `semana-02-diseno-pruebas`  
**Regla de negocio:** solo se comercializan motocicletas **Bajaj Pulsar** y **Polux** (sin repuestos, cascos ni accesorios).

## 1. Objetivo
Diseñar casos de prueba formales aplicando técnicas de caja negra (particiones de equivalencia, valores límite, tablas de decisión y transiciones de estado) para validar las funcionalidades principales de la web antes de su automatización.

## 2. Técnicas aplicadas
- **EP (Partición de Equivalencia):** agrupa entradas válidas/ inválidas (marca, categoría, documento, correo, teléfono, stock).
- **BVA (Valores Límite):** límites de DNI (8), RUC (11), teléfono (9), cantidad (1, stock, stock+1), rangos de precio.
- **DT (Tabla de Decisión):** combinaciones de condiciones (tipo documento/longitud, forma de pago, aceptación de términos, filtros combinados).
- **ST (Transición de Estado):** estados del carrito/cotización y del registro de moto (creado/actualizado/eliminado, stock disponible/insuficiente).

## 3. Convenciones
- **Prioridad:** Alta / Media / Baja.
- **Tipo:** Positivo / Negativo / Frontera.
- **Nivel sugerido:** UI (funcional), API, Integración.
- **Datos base:** seed con 10 motos (Bajaj Pulsar y Polux), precios en soles, IGV 18%.

---

## 4. Casos de prueba

| ID | Módulo | Técnica | Tipo | Prioridad | Precondiciones | Pasos | Datos de prueba | Resultado esperado |
|---|---|---|---|---:|---|---|---|---|
| CP-S02-01 | Catálogo | EP | Positivo | Alta | App en `/`, seed cargado | 1. Abrir `/`. 2. Observar listado. | N/A | Se muestran solo motos Bajaj Pulsar y Polux (10 registros), con imagen, marca, precio, categoría y badge de stock. No aparecen repuestos/accesorios. |
| CP-S02-02 | Catálogo/Búsqueda | EP | Positivo | Alta | App en `/` | 1. Ingresar texto en buscador. 2. Aplicar. | `q=NS200` | El listado muestra únicamente modelos que coinciden con "NS200" (ej. Pulsar NS200) y el contador se actualiza. |
| CP-S02-03 | Catálogo/Búsqueda | EP | Negativo | Media | App en `/` | 1. Ingresar texto inexistente. 2. Aplicar. | `q=casco` | Se muestra estado vacío "No se encontraron motocicletas"; contador en 0; no se rompe la UI. |
| CP-S02-04 | Filtros | EP | Positivo | Alta | App en `/` | 1. Seleccionar marca Bajaj Pulsar. 2. Aplicar. | `marca=Bajaj Pulsar` | Solo se listan motos con marca "Bajaj Pulsar"; ninguna Polux ni otra marca. |
| CP-S02-05 | Filtros | EP | Positivo | Alta | App en `/` | 1. Seleccionar marca Polux. 2. Aplicar. | `marca=Polux` | Solo se listan motos Polux (5 modelos del seed); contador coincide. |
| CP-S02-06 | Filtros | BVA | Frontera | Media | App en `/` | 1. Fijar rango de precio exacto al mínimo de un modelo. 2. Aplicar. | `minPrecio=5990`, `maxPrecio=5990` | Se muestra la(s) moto(s) con precio exacto S/ 5,990.00 (ej. Polux Work 150); no excluye por igualdad. |
| CP-S02-07 | Filtros | BVA | Negativo | Media | App en `/` | 1. Ingresar rango inválido (min > max). 2. Aplicar. | `minPrecio=15000`, `maxPrecio=5000` | La UI/API rechaza el rango inválido: mensaje de error claro (o sin resultados incoherentes). No se produce error 500. |
| CP-S02-08 | Filtros | DT | Positivo | Alta | App en `/` | 1. Seleccionar marca + categoría + rango. 2. Aplicar. | `marca=Bajaj Pulsar`, `categoria=Deportiva`, `min=14000`, `max=17000` | Se listan solo Bajaj Pulsar deportivas dentro del rango (NS200/RS200 según precio); contador correcto. |
| CP-S02-09 | Filtros | EP | Positivo | Media | App en `/` | 1. Seleccionar categoría. 2. Aplicar. | `categoria=Doble propósito` | Solo se muestran motos de categoría "Doble propósito" (Polux Adventure 200). |
| CP-S02-10 | Filtros | ST | Positivo | Media | Filtros aplicados (CP-S02-08) | 1. Clic en "Limpiar". 2. Observar. | N/A | Los filtros vuelven a estado inicial y el catálogo muestra nuevamente todas las motos disponibles. |
| CP-S02-11 | Ficha técnica | EP | Positivo | Alta | Existe moto id=4 | 1. Abrir `/moto/4`. | id=4 (Pulsar NS200) | Se muestra ficha completa: marca, modelo, código, categoría, cilindrada, potencia, precio, stock, color, descripción e imagen local. |
| CP-S02-12 | Ficha técnica | EP | Negativo | Alta | N/A | 1. Abrir `/moto/9999`. | id=9999 | Se responde 404 (página/API según contexto) con mensaje controlado; no error 500 ni stack trace expuesto. |
| CP-S02-13 | Ficha técnica | ST | Positivo | Alta | Moto con stock > 0 | 1. Abrir ficha. 2. Elegir color. 3. Clic "Agregar a cotización". | color=Rojo | El ítem se agrega al carrito (localStorage) con color seleccionado; badge de cotización incrementa; mensaje de confirmación visible. |
| CP-S02-14 | Ficha técnica | ST | Negativo | Alta | Moto con stock 0 (dato preparado) | 1. Abrir ficha de moto sin stock. 2. Intentar agregar a cotización. | stock=0 | Botón "Agregar a cotización" deshabilitado u operación rechazada; se muestra "Agotado"; no se agrega al carrito. |
| CP-S02-15 | Cotizador | EP | Positivo | Alta | Carrito con 1 moto (NS200 S/14990) | 1. Ir a `/cotizar`. 2. Ver resumen. | qty=1 | Subtotal S/ 14,990.00; IGV (18%) S/ 2,698.20; Total S/ 17,688.20 (cálculo correcto). |
| CP-S02-16 | Cotizador | BVA | Frontera | Alta | Carrito con 1 moto stock=4 | 1. Cambiar cantidad a 4. 2. Ver total. | qty=4 (igual al stock) | Se acepta cantidad=4; totales se recalculan correctamente (subtotal*4 + IGV 18%). |
| CP-S02-17 | Cotizador | BVA | Negativo | Alta | Carrito con 1 moto stock=4 | 1. Cambiar cantidad a 5 (o enviar qty>stock). 2. Confirmar cotización. | qty=5, stock=4 | Se rechaza por stock insuficiente (mensaje claro, HTTP 400 en API). No se descuenta stock. |
| CP-S02-18 | Cotizador | BVA | Negativo | Media | Carrito con 1 moto | 1. Cambiar cantidad a 0 o negativo. 2. Intentar continuar. | qty=0 | El sistema normaliza a 1 o rechaza la cantidad inválida; no permite total negativo/cero por cantidad inválida. |
| CP-S02-19 | Cotizador/Form | DT | Positivo | Alta | Carrito válido | 1. Tipo DNI. 2. Completar datos válidos. 3. Forma pago Contado. 4. Aceptar términos. 5. Confirmar. | DNI=12345678, tel=951000000, correo=juan@correo.com, distrito=Juliaca, pago=Contado, términos=Sí | Cotización registrada (201/confirmación UI); se muestra n° cotización y total; stock descontado en servidor. |
| CP-S02-20 | Cotizador/Form | DT | Positivo | Alta | Carrito válido | 1. Tipo RUC. 2. Datos válidos. 3. Financiamiento. 4. Aceptar términos. 5. Confirmar. | RUC=20123456789, tel=951111222, correo=empresa@correo.com, pago=Financiamiento, términos=Sí | Cotización registrada correctamente; forma de pago "Financiamiento" persistida. |
| CP-S02-21 | Cotizador/Form | BVA | Negativo | Alta | Carrito válido | 1. Seleccionar DNI. 2. Ingresar DNI de 7 dígitos. 3. Enviar. | DNI=1234567 | Validación rechaza el documento: "DNI debe tener 8 dígitos"; no se registra cotización. |
| CP-S02-22 | Cotizador/Form | BVA | Negativo | Alta | Carrito válido | 1. Seleccionar RUC. 2. Ingresar RUC de 10 dígitos. 3. Enviar. | RUC=2012345678 | Validación rechaza: "RUC debe tener 11 dígitos"; no se registra cotización. |
| CP-S02-23 | Cotizador/Form | EP | Negativo | Alta | Carrito válido | 1. Completar formulario. 2. Teléfono/correo inválidos. 3. Enviar. | tel=95100 (5 dígitos), correo=juan@correo | Se muestran errores de validación por teléfono (9 dígitos) y correo inválido; no se envía. |
| CP-S02-24 | Cotizador/Form | DT | Negativo | Alta | Carrito válido, datos personales válidos | 1. No marcar términos. 2. Confirmar. | terminos=No | Se bloquea el envío: "Debe aceptar los términos y condiciones"; no se crea cotización. |
| CP-S02-25 | Cotizador | ST | Negativo | Alta | Carrito vacío | 1. Ir a `/cotizar` sin ítems. 2. Intentar confirmar. | carrito=[] | Se muestra carrito vacío y se impide confirmar cotización (mensaje "agrega al menos una motocicleta"). |
| CP-S02-26 | Contacto | EP | Positivo | Alta | App en `/contacto` | 1. Completar formulario válido. 2. Enviar. | nombre=Ana Torres, tel=951222333, correo=ana@mail.com, mensaje="Deseo información de la Pulsar NS200" | Se muestra spinner (~800ms) y luego confirmación de envío; registro creado (API 201). |
| CP-S02-27 | Contacto | EP | Negativo | Media | App en `/contacto` | 1. Dejar campos vacíos/inválidos. 2. Enviar. | nombre="", correo="invalido", mensaje="hola" | Validación muestra errores (nombre, correo, mensaje mínimo); no se registra consulta. |
| CP-S02-28 | Admin/CRUD | EP | Positivo | Alta | App en `/admin` | 1. Clic "Nueva motocicleta". 2. Completar datos válidos. 3. Guardar. | codigo=PX-TST200, marca=Polux, modelo=Test 200, precio=8000, stock=5 | Moto creada (201) y aparece en la tabla; campos persistidos correctamente. |
| CP-S02-29 | Admin/CRUD | EP | Negativo | Alta | Existe moto con codigo BP-NS200 | 1. Crear/editar moto con código duplicado. 2. Guardar. | codigo=BP-NS200 | API responde 409 con mensaje "código ya existe"; la UI muestra error; no se duplica el registro. |
| CP-S02-30 | Admin/CRUD | ST | Positivo | Alta | Existe moto creada | 1. Editar precio/stock. 2. Guardar. 3. Eliminar con confirmación modal. | precio=15500, stock=7 | Actualización refleja nuevos valores (200); al eliminar y confirmar en modal la moto desaparece de la tabla (204) y ya no está en catálogo. |

---

## 5. Matriz de técnicas (cobertura)

| Técnica | Casos |
|---|---|
| Partición de Equivalencia (EP) | CP-S02-01,02,03,04,05,09,11,12,15,23,25,26,27,28,29 |
| Valores Límite (BVA) | CP-S02-06,07,16,17,18,21,22 |
| Tabla de Decisión (DT) | CP-S02-08,19,20,24 |
| Transición de Estado (ST) | CP-S02-10,13,14,30 |

## 6. Riesgos y observaciones
- El stock es compartido: cotizaciones concurrentes deben revalidarse en servidor (caso de prueba de integración recomendado en semana 05).
- El carrito usa `localStorage`; limpiar estado entre pruebas E2E para evitar falsos positivos.
- Precios son referenciales; las aserciones de cálculo deben basarse en los valores seed conocidos.
