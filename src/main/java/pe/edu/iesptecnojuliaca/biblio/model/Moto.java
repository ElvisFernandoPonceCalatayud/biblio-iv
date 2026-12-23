package pe.edu.iesptecnojuliaca.biblio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "motos")
public class Moto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @NotBlank
    @Column(nullable = false, length = 50)
    private String marca;

    @NotBlank
    @Column(nullable = false, length = 80)
    private String modelo;

    @NotBlank
    @Column(nullable = false, length = 50)
    private String categoria;

    @NotNull
    @Min(50)
    @Column(nullable = false)
    private Integer cilindrada;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String potencia;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "precio_soles", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioSoles;

    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Integer stock;

    @NotBlank
    @Column(nullable = false, length = 40)
    private String color;

    @NotBlank
    @Column(nullable = false, length = 800)
    private String descripcion;

    @NotBlank
    @Column(name = "ruta_imagen", nullable = false, length = 200)
    private String rutaImagen;

    public Moto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public Integer getCilindrada() { return cilindrada; }
    public void setCilindrada(Integer cilindrada) { this.cilindrada = cilindrada; }
    public String getPotencia() { return potencia; }
    public void setPotencia(String potencia) { this.potencia = potencia; }
    public BigDecimal getPrecioSoles() { return precioSoles; }
    public void setPrecioSoles(BigDecimal precioSoles) { this.precioSoles = precioSoles; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getRutaImagen() { return rutaImagen; }
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; }
}
