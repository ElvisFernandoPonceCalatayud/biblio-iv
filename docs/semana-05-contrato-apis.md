# Semana 05 — Contrato de APIs REST (Integración)

**Proyecto:** Henvi del Sur — Catálogo y venta de motocicletas (Bajaj Pulsar y Polux)  
**Rama:** `semana-05-diseno-integracion-api`  
**Base URL:** `http://localhost:8080`  
**Formato:** JSON (`Content-Type: application/json`)  
**BD:** H2 en memoria (seed `data.sql`).

## 1. Convenciones de respuesta

### Éxito
- `200 OK`: consulta/actualización exitosa.
- `201 Created`: recurso creado.
- `204 No Content`: eliminación exitosa (cuando aplica).

### Error (JSON consistente)
`GlobalExceptionHandler` (`@RestControllerAdvice`) devuelve:

```json
{
  "timestamp": "2026-12-23T00:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Detalle del error",
  "path": "/api/..."
}
```

Con validaciones (`@Valid`) puede incluir:
```json
{
  "timestamp": "...",
  "status": 400,
  "error": "Bad Request",
  "message": "Error de validación",
  "path": "/api/motos",
  "errors": {
    "codigo": "must not be blank"
  }
}
```

### Códigos usados
| Código | Significado | Uso |
|---|---|---|
| 200 OK | OK | GET/PUT exitoso |
| 201 Created | Creado | POST exitoso |
| 204 No Content | Sin contenido | DELETE exitoso |
| 400 Bad Request | Solicitud inválida | Validación, regla de negocio, stock insuficiente, rango inválido |
| 404 Not Found | No encontrado | Recurso inexistente |
| 409 Conflict | Conflicto | Código de moto duplicado |
| 500 Internal Server Error | Error controlado | Excepción no esperada (manejada por handler) |

---

## 2. API Motos — `/api/motos`

### 2.1 Listar motos
- **GET** `/api/motos`
- **Query params (opcionales):**
  - `q` (texto: modelo/marca/categoría/código/descripción)
  - `marca` (`Bajaj Pulsar` | `Polux`)
  - `categoria` (`Urbana` | `Deportiva` | `Utilitaria` | `Doble propósito`)
  - `minPrecio`, `maxPrecio` (decimal)
  - `orden` (`precioAsc`, `precioDesc`, `cilindradaDesc`, `nombreAsc`)

**Ejemplo:** `GET /api/motos?marca=Bajaj%20Pulsar&categoria=Deportiva&orden=precioAsc`

**Respuesta 200:**
```json
[
  {
    "id": 4,
    "codigo": "BP-NS200",
    "marca": "Bajaj Pulsar",
    "modelo": "NS200",
    "categoria": "Deportiva",
    "cilindrada": 200,
    "potencia": "24.1 HP @ 9750 rpm",
    "precioSoles": 14990.00,
    "stock": 4,
    "color": "Blanco Azul",
    "descripcion": "...",
    "rutaImagen": "/img/moto-ns200.svg"
  }
]
```

**Errores:** `400` si `minPrecio > maxPrecio`.

### 2.2 Obtener moto por ID
- **GET** `/api/motos/{id}`

**Respuesta 200:** objeto moto.  
**Respuesta 404:**
```json
{"status":404,"error":"Not Found","message":"Motocicleta no encontrada con id: 9999","path":"/api/motos/9999"}
```

### 2.3 Crear moto
- **POST** `/api/motos`

**Request:**
```json
{
  "codigo": "PX-TEST01",
  "marca": "Polux",
  "modelo": "Test 150",
  "categoria": "Urbana",
  "cilindrada": 150,
  "potencia": "12 HP @ 8000 rpm",
  "precioSoles": 6500.00,
  "stock": 5,
  "color": "Negro",
  "descripcion": "Moto de prueba",
  "rutaImagen": "/img/moto-str150.svg"
}
```

**Respuesta 201:** moto creada (con `id` asignado).  
**Respuesta 400:** validación/regla de negocio (marca no permitida, precio/stock negativo, campos faltantes).  
**Respuesta 409:** código duplicado.

### 2.4 Actualizar moto
- **PUT** `/api/motos/{id}`

**Request:** mismo cuerpo que crear.  
**Respuesta 200:** moto actualizada.  
**Errores:** `400` validación, `404` no existe, `409` código duplicado con otra moto.

### 2.5 Eliminar moto
- **DELETE** `/api/motos/{id}`

**Respuesta 204:** eliminada.  
**Respuesta 404:** no existe.

---

## 3. API Cotizaciones — `/api/cotizaciones`

### 3.1 Listar cotizaciones
- **GET** `/api/cotizaciones`
- **Respuesta 200:** arreglo de cotizaciones.

### 3.2 Obtener cotización
- **GET** `/api/cotizaciones/{id}`
- **Respuesta 200 / 404.**

### 3.3 Crear cotización
- **POST** `/api/cotizaciones`

**Request:**
```json
{
  "tipoDocumento": "DNI",
  "numeroDocumento": "12345678",
  "nombreCliente": "Juan Perez",
  "telefono": "951000000",
  "correo": "juan@correo.com",
  "distrito": "Juliaca",
  "formaPago": "Contado",
  "aceptaTerminos": true,
  "detalles": [
    { "motoId": 4, "cantidad": 1 }
  ]
}
```

**Reglas de servidor:**
- DNI 8 dígitos / RUC 11 dígitos. Teléfono 9 dígitos. Correo válido.
- Forma de pago: `Contado` o `Financiamiento`. Acepta términos obligatorio.
- Calcula `subtotal`, `igv = subtotal * 0.18` (2 decimales), `total = subtotal + igv`.
- Descuenta stock por detalle; si stock insuficiente -> 400.

**Respuesta 201 (ejemplo):**
```json
{
  "id": 1,
  "tipoDocumento": "DNI",
  "numeroDocumento": "12345678",
  "nombreCliente": "Juan Perez",
  "subtotal": 14990.00,
  "igv": 2698.20,
  "total": 17688.20,
  "detalles": [ ... ]
}
```

**Errores:**
- `400` datos inválidos (DNI/RUC/teléfono/correo/términos/detalle vacío).
- `400` stock insuficiente.
- `404` moto no encontrada.

### 3.4 Eliminar cotización
- **DELETE** `/api/cotizaciones/{id}`
- **Respuesta 204:** eliminada (repone stock).  
- **Respuesta 404:** no existe.

---

## 4. API Contacto — `/api/contacto`

### 4.1 Listar consultas
- **GET** `/api/contacto`
- **Respuesta 200:** arreglo.

### 4.2 Crear consulta
- **POST** `/api/contacto`

**Request:**
```json
{
  "nombre": "Ana Torres",
  "correo": "ana@mail.com",
  "telefono": "951222333",
  "mensaje": "Deseo información de la Pulsar NS200"
}
```

**Respuesta 201:** contacto creado (con `id`, `fecha`).  
**Respuesta 400:** campos vacíos/invalidos (nombre, correo, teléfono, mensaje).

---

## 5. Matriz de cobertura de integración (Semana 05)

| Endpoint | Caso | HTTP esperado |
|---|---|---:|
| GET /api/motos | Listar catálogo | 200 |
| GET /api/motos?marca=&categoria= | Filtros | 200 |
| GET /api/motos/{id} | Existe | 200 |
| GET /api/motos/{id} | No existe | 404 |
| POST /api/motos | Válido | 201 |
| POST /api/motos | Inválido | 400 |
| POST /api/motos | Código duplicado | 409 |
| PUT /api/motos/{id} | Actualizar válido | 200 |
| DELETE /api/motos/{id} + GET | Eliminar y confirmar | 204/404 |
| POST /api/cotizaciones | Válida (descuenta stock, calcula IGV) | 201 |
| POST /api/cotizaciones | Stock insuficiente | 400 |
| POST /api/cotizaciones | DNI inválido | 400 |
| POST /api/contacto | Válida | 201 |
| POST /api/contacto | Campos vacíos | 400 |
