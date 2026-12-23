package pe.edu.iesptecnojuliaca.biblio.controller.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.iesptecnojuliaca.biblio.model.Moto;
import pe.edu.iesptecnojuliaca.biblio.service.MotoService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/motos")
public class MotoApiController {

    private final MotoService motoService;

    public MotoApiController(MotoService motoService) {
        this.motoService = motoService;
    }

    @GetMapping
    public List<Moto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) BigDecimal minPrecio,
            @RequestParam(required = false) BigDecimal maxPrecio,
            @RequestParam(required = false) String orden) {
        return motoService.listar(q, marca, categoria, minPrecio, maxPrecio, orden);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Moto> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(motoService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<Moto> crear(@Valid @RequestBody Moto moto) {
        Moto creada = motoService.crear(moto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Moto> actualizar(@PathVariable Long id, @Valid @RequestBody Moto moto) {
        return ResponseEntity.ok(motoService.actualizar(id, moto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        motoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
