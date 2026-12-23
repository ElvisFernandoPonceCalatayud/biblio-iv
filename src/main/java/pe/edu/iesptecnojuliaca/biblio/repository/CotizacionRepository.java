package pe.edu.iesptecnojuliaca.biblio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.iesptecnojuliaca.biblio.model.Cotizacion;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {
}
