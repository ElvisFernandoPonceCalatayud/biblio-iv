package pe.edu.iesptecnojuliaca.biblio.service;

import org.springframework.stereotype.Service;
import pe.edu.iesptecnojuliaca.biblio.model.Contacto;
import pe.edu.iesptecnojuliaca.biblio.repository.ContactoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContactoService {
    private final ContactoRepository contactoRepository;

    public ContactoService(ContactoRepository contactoRepository) {
        this.contactoRepository = contactoRepository;
    }

    public List<Contacto> listar() {
        return contactoRepository.findAll();
    }

    public Contacto crear(Contacto contacto) {
        contacto.setId(null);
        contacto.setFecha(LocalDateTime.now());
        return contactoRepository.save(contacto);
    }
}
