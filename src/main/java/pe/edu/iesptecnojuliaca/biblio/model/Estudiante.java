package pe.edu.iesptecnojuliaca.biblio.model;

public class Estudiante {
    private int id;
    private String nombre;
    private String carrera; // opcional

    public Estudiante() {
    }

    public Estudiante(int id, String nombre, String carrera) {
        this.id = id;
        this.nombre = nombre;
        this.carrera = carrera;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }
}


/*public class Estudiante {

    private Long id;
    private String nombre;
    private boolean activo;

    // Constructor vacío (buena práctica tenerlo)
    public Estudiante() {
    }

    // Constructor que usa tu Repositorio
    public Estudiante(Long id, String nombre, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.activo = activo;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}*/