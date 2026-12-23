package pe.edu.iesptecnojuliaca.biblio.service;

import org.springframework.stereotype.Service;
import pe.edu.iesptecnojuliaca.biblio.exception.BadRequestException;

import java.util.Locale;
import java.util.Set;

@Service
public class ValidacionClienteService {

    private static final Set<String> TIPOS_DOCUMENTO = Set.of("DNI", "RUC");
    private static final Set<String> FORMAS_PAGO = Set.of("CONTADO", "FINANCIAMIENTO");

    public void validarTipoDocumento(String tipoDocumento) {
        String tipo = normalizar(tipoDocumento);
        if (!TIPOS_DOCUMENTO.contains(tipo)) {
            throw new BadRequestException("El tipo de documento debe ser DNI o RUC");
        }
    }

    public void validarNumeroDocumento(String tipoDocumento, String numeroDocumento) {
        String tipo = normalizar(tipoDocumento);
        String num = numeroDocumento == null ? "" : numeroDocumento.trim();
        if ("DNI".equals(tipo)) {
            if (!num.matches("\\d{8}")) {
                throw new BadRequestException("El DNI debe tener 8 dígitos");
            }
        } else if ("RUC".equals(tipo)) {
            if (!num.matches("\\d{11}")) {
                throw new BadRequestException("El RUC debe tener 11 dígitos");
            }
        } else {
            throw new BadRequestException("El tipo de documento debe ser DNI o RUC");
        }
    }

    public void validarTelefono(String telefono) {
        String tel = telefono == null ? "" : telefono.trim();
        if (!tel.matches("\\d{9}")) {
            throw new BadRequestException("El teléfono debe tener 9 dígitos");
        }
    }

    public void validarCorreo(String correo) {
        String c = correo == null ? "" : correo.trim();
        // Validación simple y determinística (suficiente para reglas de negocio del proyecto)
        if (!c.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new BadRequestException("El correo electrónico no es válido");
        }
    }

    public void validarFormaPago(String formaPago) {
        String fp = normalizar(formaPago);
        if (!FORMAS_PAGO.contains(fp)) {
            throw new BadRequestException("La forma de pago debe ser Contado o Financiamiento");
        }
    }

    public void validarAceptaTerminos(Boolean aceptaTerminos) {
        if (aceptaTerminos == null || !aceptaTerminos) {
            throw new BadRequestException("Debe aceptar los términos y condiciones");
        }
    }

    public String normalizarFormaPago(String formaPago) {
        String fp = normalizar(formaPago);
        if ("CONTADO".equals(fp)) return "Contado";
        if ("FINANCIAMIENTO".equals(fp)) return "Financiamiento";
        return formaPago == null ? "" : formaPago.trim();
    }

    public boolean esMarcaPermitida(String marca) {
        String m = normalizar(marca);
        return "BAJAJ PULSAR".equals(m) || "POLUX".equals(m);
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
