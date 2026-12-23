package pe.edu.iesptecnojuliaca.biblio.controller.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.iesptecnojuliaca.biblio.dto.CotizacionRequest;
import pe.edu.iesptecnojuliaca.biblio.model.Cotizacion;
import pe.edu.iesptecnojuliaca.biblio.service.CotizacionService;

import java.util.List;

@RestController
@RequestMapping("/api/cotizaciones")
public class CotizacionApiController {

    private final CotizacionService cotizacionService;

    public CotizacionApiController(CotizacionService cotizacionService) {
        this.cotizacionService = cotizacionService;
    }

    @GetMapping
    public List<Cotizacion> listar() {
        return cotizacionService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cotizacion> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(cotizacionService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<Cotizacion> crear(@Valid @RequestBody CotizacionRequest request) {
        Cotizacion creada = cotizacionService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cotizacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
