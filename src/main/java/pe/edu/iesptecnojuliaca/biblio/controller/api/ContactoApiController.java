package pe.edu.iesptecnojuliaca.biblio.controller.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.iesptecnojuliaca.biblio.model.Contacto;
import pe.edu.iesptecnojuliaca.biblio.service.ContactoService;

import java.util.List;

@RestController
@RequestMapping("/api/contacto")
public class ContactoApiController {

    private final ContactoService contactoService;

    public ContactoApiController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @GetMapping
    public List<Contacto> listar() {
        return contactoService.listar();
    }

    @PostMapping
    public ResponseEntity<Contacto> crear(@Valid @RequestBody Contacto contacto) {
        Contacto creado = contactoService.crear(contacto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}
