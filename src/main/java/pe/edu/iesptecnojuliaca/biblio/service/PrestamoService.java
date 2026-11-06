package pe.edu.iesptecnojuliaca.biblio.service;

import org.springframework.stereotype.Service;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;
import pe.edu.iesptecnojuliaca.biblio.repository.LibroRepository;

@Service
public class PrestamoService {

    private final LibroRepository libroRepository;

    public PrestamoService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public boolean evaluarPrestamo(int idEstudiante, int idLibro) {
        Libro libro = libroRepository.buscarPorId(idLibro);

        // Regla 1: El libro debe existir y tener stock
        if (libro == null || libro.getStock() <= 0) {
            return false;
        }

        // Regla 2: (Opcional) Validar que el estudiante no tenga muchos préstamos.
        // Por ahora, si hay stock, autorizamos y restamos 1.
        libro.setStock(libro.getStock() - 1);
        return true;
    }
}



/*
import org.springframework.stereotype.Service;
import pe.edu.iesptecnojuliaca.biblio.model.Estudiante;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;

import java.util.Optional;

@Service
public class PrestamoService {

    private final EstudianteRepository estudianteRepository;

    // Inyectamos el repositorio
    public PrestamoService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    // --- TU MÉTODO ORIGINAL (No cambia, tus pruebas JUnit siguen pasando) ---
    public boolean puedePrestar(int stock, boolean lectorActivo, int prestamosActivos) {
        if (stock <= 0) {
            return false;
        }
        if (!lectorActivo) {
            return false;
        }
        if (prestamosActivos >= 3) {
            return false;
        }
        return true;
    }

    // --- NUEVO MÉTODO QUE VALIDA LA EXISTENCIA ---
    public boolean evaluarPrestamoPorId(Long idEstudiante, int stock, int prestamosActivos) {
        // 1. Buscamos al estudiante en el repositorio
        Optional<Estudiante> estudianteOpt = estudianteRepository.buscarPorId(idEstudiante);

        // 2. Si no existe, denegamos el préstamo
        if (estudianteOpt.isEmpty()) {
            System.out.println("El estudiante con ID " + idEstudiante + " no existe.");
            return false;
        }

        // 3. Si existe, extraemos sus datos y llamamos al método original
        Estudiante estudiante = estudianteOpt.get();
        return puedePrestar(stock, estudiante.isActivo(), prestamosActivos);
    }
}*/