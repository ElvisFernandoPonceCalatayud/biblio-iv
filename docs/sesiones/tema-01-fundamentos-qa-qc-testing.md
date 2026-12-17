# Tema 01 - Fundamentos de QA/QC y Testing

**Proyecto:** biblio-iv (BiblioTech)  
**Objetivo:** distinguir aseguramiento de calidad (QA) y control de calidad (QC), y definir los casos de prueba y criterios de aceptación iniciales de biblio-iv.

## 1. QA vs. QC

| Concepto | Enfoque | Pregunta clave | Actividades en biblio-iv |
|---|---|---|---|
| QA (Aseguramiento de la Calidad) | Preventivo, orientado al proceso | ¿Estamos construyendo el producto correctamente? | Definir criterios de aceptación, revisiones de codigo, estandares de pruebas |
| QC (Control de la Calidad) | Correctivo, orientado al producto | ¿El producto cumple lo esperado? | Ejecutar pruebas unitarias, de API y E2E; registrar defectos |

## 2. Terminologia esencial

- **Error:** equivocacion humana al escribir codigo o definir un requisito.
- **Defecto (bug):** imperfeccion presente en el codigo o documento.
- **Fallo:** manifestacion del defecto durante la ejecucion.
- **Caso de prueba:** conjunto de precondiciones, entradas, pasos y resultado esperado.
- **Criterio de aceptacion:** condicion que debe cumplirse para considerar terminada una historia o funcionalidad.

## 3. Casos de prueba iniciales de biblio-iv

| ID | Funcionalidad | Entrada | Resultado esperado |
|---|---|---|---|
| CP-01 | Listar libros | GET /libros | HTTP 200 y lista con 3 libros |
| CP-02 | Obtener libro existente | GET /libros/2 | HTTP 200 y titulo "Spring Boot basico" |
| CP-03 | Obtener libro inexistente | GET /libros/99 | Respuesta controlada sin romper la aplicacion |
| CP-04 | Prestamo sin stock | stock = 0 | Prestamo DENEGADO |
| CP-05 | Lector inactivo | lectorActivo = false | Prestamo DENEGADO |
| CP-06 | Limite de prestamos | prestamosActivos = 3 | Prestamo DENEGADO |
| CP-07 | Prestamo valido | stock > 0, activo, prestamos < 3 | Prestamo AUTORIZADO |
| CP-08 | Estudiante inexistente | idEstudiante = 999 | Prestamo DENEGADO |

## 4. Criterios de aceptacion (formato Given/When/Then)

### CA-01 - Catalogo disponible
- **Given** que la aplicacion Spring Boot esta iniciada,
- **When** un cliente solicita `GET /libros`,
- **Then** recibe HTTP 200 con un arreglo JSON de 3 libros.

### CA-02 - Evaluacion de prestamo
- **Given** un estudiante registrado y activo con menos de 3 prestamos,
- **When** se evalua el prestamo con stock disponible,
- **Then** la API responde HTTP 200 con el mensaje "Prestamo AUTORIZADO".

### CA-03 - Rechazo por stock
- **Given** un libro sin stock,
- **When** se evalua el prestamo,
- **Then** la API responde HTTP 400 con el mensaje "Prestamo DENEGADO".

## 5. Plantilla para nuevos casos

```text
ID:
Modulo:
Escenario:
Precondiciones:
Datos de entrada:
Pasos:
Resultado esperado:
Prioridad (Alta/Media/Baja):
Criterio de aceptacion relacionado:
```