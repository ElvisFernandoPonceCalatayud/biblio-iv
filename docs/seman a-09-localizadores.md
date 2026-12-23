# Semana 09 - Localizadores tradicionales y operaciones en Selenium

## Localizadores tradicionales (By.*)

### 1. `By.id`
- **Descripción**: Localiza un elemento por su atributo `id` HTML.
- **Elemento HTML ejemplo**: `<input id="filtroTexto" type="text" />`
- **Operaciones comunes**: `sendKeys`, `clear`, `getAttribute`, `isDisplayed`, `isEnabled`, `click`
- **Casos de uso en el test**:
  - Campo de búsqueda `filtroTexto` (`LocalizadoresTradicionalesTest.java` - prueba 1)
  - Selector de marca `filtroMarca` (`...` - prueba 1)
  - Botón aplicar `btnAplicarFiltros` (`...` - prueba 1)
  - Selector de color `selectColor` (`...` - prueba 3)
  - Botón agregar `btnAgregarCotizacion` (`...` - prueba 3)
  - Campos en formulario cotizar (`...` - prueba 4)
  - Campos en formulario contacto (`...` - prueba 5)

### 2. `By.name`
- **Descripción**: Localiza un elemento por su atributo `name` HTML. Útil para elementos sin id, especialmente radios, checkboxes y selects.
- **Elemento HTML ejemplo**: `<input name="tipoDocumento" type="radio" value="DNI" />`
- **Operaciones comunes**: `sendKeys`, `clear`, `getAttribute`, `isDisplayed`, `isEnabled`, `isSelected`, `click`
- **Casos de uso en el test**:
  - Radio `tipoDocumento` (`...` - prueba 4)
  - Campo `numeroDocumento` (`...` - prueba 4)
  - Campo `nombreCliente` (`...` - prueba 4)
  - Campo `telefonoCliente` (`...` - prueba 4)
  - Campo `correoCliente` (`...` - prueba 4)
  - Select `distritoCliente` (`...` - prueba 4)
  - Radio `formaPago` (`...` - prueba 4)
  - Checkbox `aceptaTerminos` (`...` - prueba 4)
  - Campos en formulario contacto (`...` - prueba 5)

### 3. `By.className`
- **Descripción**: Localiza uno o más elementos por su atributo `class` HTML. Retorna todos los elementos que tengan esa clase.
- **Elemento HTML ejemplo**: `<div class="moto-card">...</div>`
- **Operaciones comunes**: `findElements` (retorna lista), `getText`, `isDisplayed`, `isEnabled`, `click` (sobre cada elemento)
- **Casos de uso en el test**:
  - Tarjetas de moto `.moto-card` (`...` - prueba 1)
  - Etiquetas `.form-label` (`...` - prueba 5)

### 4. `By.tagName`
- **Descripción**: Localiza elementos por el nombre de la etiqueta HTML (`div`, `span`, `h1`, `img`, `button`, etc.).
- **Elemento HTML ejemplo**: `<h1>Motocicletas Henvi del Sur</h1>`, `<img src="...">`, `<button>Enviar</button>`
- **Operaciones comunes**: `getText`, `getAttribute` (src, alt), `isDisplayed`, `click` (sobre botones)
- **Casos de uso en el test**:
  - Encabezado `h1` (`...` - prueba 1)
  - Imágenes `img` (`...` - prueba 1)
  - Botones `button` (`...` - prueba 5)
  - Varios h1 en diferentes páginas (`...` - pruebas 2, 3, 4, 5)

### 5. `By.linkText`
- **Descripción**: Localiza un enlace por su texto exacto. El texto debe ser idéntico al contenido del elemento `<a>`.
- **Elemento HTML ejemplo**: `<a href="/contacto">Contacto</a>`
- **Operaciones comunes**: `click`, `getAttribute` (href), `isDisplayed`, `isEnabled`
- **Casos de uso en el test**:
  - Enlace "Contacto" (`...` - prueba 2)
  - Enlace "Cotizar" (`...` - prueba 2)
  - Enlace "Admin" (`...` - prueba 2)

### 6. `By.partialLinkText`
- **Descripción**: Localiza un enlace por una porción de su texto. Es útil cuando el enlace tiene un texto largo o dinámico.
- **Elemento HTML ejemplo**: `<a href="#detalleSpecs">Ver ficha técnica completa</a>`
- **Operaciones comunes**: `click`, `getAttribute` (href), `isDisplayed`, `getText`
- **Casos de uso en el test**:
  - Enlace "Ver ficha técnica" (`...` - prueba 3, texto parcial "ficha")

---

## Operaciones en Selenium WebDriver

### `sendKeys`
- **Descripción**: Escribe texto en un elemento input o textarea.
- **Firma**: `element.sendKeys(CharSequence... text)`
- **Casos de uso**: Escribir en campos de búsqueda, formularios de cotización y contacto.

### `clear`
- **Descripción**: Limpia el contenido de un elemento input o textarea.
- **Firma**: `element.clear()`
- **Casos de uso**: Limpiar campo de búsqueda antes de nueva consulta, limpiar campos de formulario antes de escribir valores nuevos.

### `click`
- **Descripción**: Realiza clic sobre un elemento (botón, enlace, checkbox, radio, etc.).
- **Firma**: `element.click()`
- **Nota**: Si el elemento no es interactuable directamente, se usa JavaScript executor como fallback (`clickSafe` en el test).

### `getText`
- **Descripción**: Obtiene el texto visible contenido en un elemento.
- **Firma**: `element.getText()`
- **Casos de uso**: Verificar el contenido de encabezados, tarjetas, etiquetas, toasts de confirmación.

### `getAttribute`
- **Descripción**: Obtiene el valor de un atributo HTML específico del elemento.
- **Firma**: `element.getAttribute(String name)`
- **Casos de uso**: Validar valor de inputs (`value`), href de enlaces, atributo `alt` de imágenes, datos personalizados (`data-*`).

### `isDisplayed`
- **Descripción**: Verifica si el elemento está visible en la DOM y no está oculto por CSS.
- **Firma**: `element.isDisplayed()`
- **Casos de uso**: Verificar visibilidad de encabezados, tarjetas, botones, mensajes de toast, campos de formulario.

### `isEnabled`
- **Descripción**: Verifica si el elemento está habilitado (enabled) y no está deshabilitado por atributo `disabled` ni por CSS.
- **Firma**: `element.isEnabled()`
- **Casos de uso**: Verificar que un botón de aplicar filtros esté habilitado, que un campo de entrada esté activo.

### `isSelected`
- **Descripción**: Verifica si un elemento de tipo radio, checkbox o select option está seleccionado.
- **Firma**: `element.isSelected()`
- **Casos de uso**: Validar selección de radio buttons (tipoDocumento, formaPago), checkbox (aceptaTerminos), y opciones de select.

---

## Resumen de mapeo de elementos HTML

| Localizador | Selector Ejemplo | Elemento HTML | Operaciones Clave |
|-------------|------------------|---------------|-------------------|
| `By.id` | `#filtroTexto` | `<input id="filtroTexto">` | sendKeys, clear, getAttribute, isDisplayed, isEnabled, click |
| `By.name` | `tipoDocumento` | `<input name="tipoDocumento" type="radio">` | sendKeys, clear, getAttribute, isDisplayed, isEnabled, isSelected, click |
| `By.className` | `.moto-card` | `<div class="moto-card">` | findElements, getText, isDisplayed, isEnabled, click |
| `By.tagName` | `h1` / `img` / `button` | `<h1>`, `<img>`, `<button>` | getText, getAttribute, isDisplayed, click |
| `By.linkText` | `Contacto` | `<a href="/contacto">Contacto</a>` | click, getAttribute, isDisplayed, isEnabled |
| `By.partialLinkText` | `ficha` | `<a href="#detalle">Ver ficha técnica</a>` | click, getAttribute, isDisplayed, getText |