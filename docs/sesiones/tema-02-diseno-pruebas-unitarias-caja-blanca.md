# Tema 02 - Diseno de pruebas unitarias: camino basico y caja blanca

**Objetivo:** aplicar analisis de camino basico y cobertura de ramas sobre el codigo de biblio-iv.

## 1. Metodo analizado: PrestamoService.puedePrestar

```java
public boolean puedePrestar(int stock, boolean lectorActivo, int prestamosActivos) {
    if (stock <= 0) return false;              // D1
    if (!lectorActivo) return false;           // D2
    if (prestamosActivos >= 3) return false;  // D3
    return true;
}
```

### Complejidad ciclomatica de McCabe

`V(G) = N - E + 2` o, para decisiones binarias, `V(G) = D + 1`.

- Decisiones: D1, D2 y D3 -> `D = 3`
- Complejidad: `V(G) = 3 + 1 = 4`
- Caminos independientes minimos: **4**

## 2. Caminos independientes

| Camino | Condiciones | Resultado |
|---|---|---|
| CB-01 | stock <= 0 | false |
| CB-02 | stock > 0 y lectorActivo = false | false |
| CB-03 | stock > 0, activo, prestamosActivos >= 3 | false |
| CB-04 | stock > 0, activo, prestamosActivos < 3 | true |

## 3. Valores frontera

- `stock`: 0, 1, -1
- `prestamosActivos`: 2, 3, 4
- `lectorActivo`: true, false

## 4. Cobertura esperada

| Metrica | Objetivo |
|---|---|
| Cobertura de sentencias | 100% de puedePrestar |
| Cobertura de ramas | 100% (4 caminos) |
| Casos minimos | 4 casos independientes + fronteras |

La implementacion automatizada de estos caminos se encuentra en
`src/test/java/pe/edu/iesptecnojuliaca/biblio/CaminoBasicoPrestamoTest.java`.