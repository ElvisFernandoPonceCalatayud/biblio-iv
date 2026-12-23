package pe.edu.iesptecnojuliaca.biblio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.iesptecnojuliaca.biblio.model.Contacto;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {
}
