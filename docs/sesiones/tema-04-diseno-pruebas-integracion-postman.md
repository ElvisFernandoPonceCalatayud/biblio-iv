# Tema 04 - Diseno de pruebas de integracion con Postman

**Objetivo:** disenar y ejecutar pruebas de integracion sobre la API REST de biblio-iv.

## 1. Endpoints a probar

| Metodo | Endpoint | Proposito | Codigo esperado |
|---|---|---|---|
| GET | `/libros` | Listar catalogo | 200 |
| GET | `/libros/{id}` | Obtener un libro | 200 |
| GET | `/api/prestamos/evaluar?idEstudiante=1&stock=1&prestamosActivos=0` | Evaluar prestamo | 200 |

## 2. Coleccion Postman

Importar `postman/biblio-iv.postman_collection.json` en Postman y ejecutar la carpeta **Biblioteca**.

### Pruebas incluidas

1. **Listar libros:** valida estado 200, cuerpo JSON no vacio y arreglo de 3 elementos.
2. **Obtener libro por ID:** valida estado 200 y titulo del libro solicitado.
3. **Evaluar prestamo:** valida estado esperado segun los parametros enviados.

## 3. Ejemplo de script de prueba

```javascript
pm.test("Estado HTTP 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Respuesta JSON con libros", function () {
    const libros = pm.response.json();
    pm.expect(libros).to.be.an("array").that.is.not.empty;
});
```

## 4. Ejecucion manual

1. Iniciar la aplicacion: `.\mvnw.cmd spring-boot:run`
2. Abrir Postman, importar la coleccion y seleccionar el entorno local.
3. Ejecutar cada request o la coleccion completa con Collection Runner.