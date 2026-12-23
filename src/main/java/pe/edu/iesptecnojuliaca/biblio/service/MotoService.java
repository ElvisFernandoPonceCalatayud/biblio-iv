package pe.edu.iesptecnojuliaca.biblio.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.biblio.exception.BadRequestException;
import pe.edu.iesptecnojuliaca.biblio.exception.DuplicateCodigoException;
import pe.edu.iesptecnojuliaca.biblio.exception.ResourceNotFoundException;
import pe.edu.iesptecnojuliaca.biblio.model.Moto;
import pe.edu.iesptecnojuliaca.biblio.repository.MotoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class MotoService {
    private static final Set<String> MARCAS_PERMITIDAS = Set.of("BAJAJ PULSAR", "POLUX");

    private final MotoRepository motoRepository;

    public MotoService(MotoRepository motoRepository) {
        this.motoRepository = motoRepository;
    }

    public List<Moto> listar(String q, String marca, String categoria, BigDecimal minPrecio, BigDecimal maxPrecio, String orden) {
        Specification<Moto> spec = (root, query, cb) -> cb.conjunction();

        if (q != null && !q.isBlank()) {
            String like = "%" + q.toLowerCase(Locale.ROOT).trim() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("modelo")), like),
                    cb.like(cb.lower(root.get("marca")), like),
                    cb.like(cb.lower(root.get("categoria")), like),
                    cb.like(cb.lower(root.get("codigo")), like),
                    cb.like(cb.lower(root.get("descripcion")), like)
            ));
        }
        if (marca != null && !marca.isBlank()) {
            String m = marca.trim();
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("marca")), m.toLowerCase(Locale.ROOT)));
        }
        if (categoria != null && !categoria.isBlank()) {
            String c = categoria.trim();
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("categoria")), c.toLowerCase(Locale.ROOT)));
        }
        if (minPrecio != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("precioSoles"), minPrecio));
        }
        if (maxPrecio != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("precioSoles"), maxPrecio));
        }
        if (minPrecio != null && maxPrecio != null && minPrecio.compareTo(maxPrecio) > 0) {
            throw new BadRequestException("El precio mínimo no puede ser mayor que el máximo");
        }

        Sort sort = switch (orden == null ? "" : orden) {
            case "precioAsc" -> Sort.by(Sort.Direction.ASC, "precioSoles");
            case "precioDesc" -> Sort.by(Sort.Direction.DESC, "precioSoles");
            case "cilindradaDesc" -> Sort.by(Sort.Direction.DESC, "cilindrada");
            case "nombreAsc" -> Sort.by(Sort.Direction.ASC, "modelo");
            default -> Sort.by(Sort.Direction.ASC, "marca").and(Sort.by(Sort.Direction.ASC, "modelo"));
        };

        return motoRepository.findAll(spec, sort);
    }

    public Moto obtener(Long id) {
        return motoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Motocicleta no encontrada con id: " + id));
    }

    @Transactional
    public Moto crear(Moto moto) {
        normalizarYValidar(moto);
        if (motoRepository.existsByCodigo(moto.getCodigo())) {
            throw new DuplicateCodigoException("Ya existe una motocicleta con el código: " + moto.getCodigo());
        }
        moto.setId(null);
        return motoRepository.save(moto);
    }

    @Transactional
    public Moto actualizar(Long id, Moto moto) {
        Moto existente = obtener(id);
        normalizarYValidar(moto);
        if (motoRepository.existsByCodigoAndIdNot(moto.getCodigo(), id)) {
            throw new DuplicateCodigoException("Ya existe otra motocicleta con el código: " + moto.getCodigo());
        }
        existente.setCodigo(moto.getCodigo());
        existente.setMarca(moto.getMarca());
        existente.setModelo(moto.getModelo());
        existente.setCategoria(moto.getCategoria());
        existente.setCilindrada(moto.getCilindrada());
        existente.setPotencia(moto.getPotencia());
        existente.setPrecioSoles(moto.getPrecioSoles());
        existente.setStock(moto.getStock());
        existente.setColor(moto.getColor());
        existente.setDescripcion(moto.getDescripcion());
        existente.setRutaImagen(moto.getRutaImagen());
        return motoRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Moto existente = obtener(id);
        motoRepository.delete(existente);
    }

    private void normalizarYValidar(Moto moto) {
        if (moto.getMarca() == null) throw new BadRequestException("La marca es obligatoria");
        String marca = moto.getMarca().trim();
        String marcaUpper = marca.toUpperCase(Locale.ROOT);
        if (!MARCAS_PERMITIDAS.contains(marcaUpper)) {
            throw new BadRequestException("Solo se permiten motocicletas de las marcas Bajaj Pulsar y Polux");
        }
        // Normalizar nombre bonito
        if (marcaUpper.equals("BAJAJ PULSAR")) moto.setMarca("Bajaj Pulsar");
        else moto.setMarca("Polux");
        if (moto.getCodigo() != null) moto.setCodigo(moto.getCodigo().trim().toUpperCase(Locale.ROOT));
        if (moto.getPrecioSoles() != null && moto.getPrecioSoles().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("El precio no puede ser negativo");
        }
        if (moto.getStock() != null && moto.getStock() < 0) {
            throw new BadRequestException("El stock no puede ser negativo");
        }
    }
}
