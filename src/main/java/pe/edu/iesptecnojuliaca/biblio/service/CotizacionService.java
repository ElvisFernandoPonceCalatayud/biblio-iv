package pe.edu.iesptecnojuliaca.biblio.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.biblio.dto.CotizacionRequest;
import pe.edu.iesptecnojuliaca.biblio.dto.DetalleRequest;
import pe.edu.iesptecnojuliaca.biblio.exception.BadRequestException;
import pe.edu.iesptecnojuliaca.biblio.exception.ResourceNotFoundException;
import pe.edu.iesptecnojuliaca.biblio.model.Cotizacion;
import pe.edu.iesptecnojuliaca.biblio.model.DetalleCotizacion;
import pe.edu.iesptecnojuliaca.biblio.model.Moto;
import pe.edu.iesptecnojuliaca.biblio.repository.CotizacionRepository;
import pe.edu.iesptecnojuliaca.biblio.repository.MotoRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CotizacionService {
    private static final BigDecimal IGV_RATE = new BigDecimal("0.18");

    private final CotizacionRepository cotizacionRepository;
    private final MotoRepository motoRepository;
    private final ValidacionClienteService validacionClienteService;

    public CotizacionService(CotizacionRepository cotizacionRepository,
                             MotoRepository motoRepository,
                             ValidacionClienteService validacionClienteService) {
        this.cotizacionRepository = cotizacionRepository;
        this.motoRepository = motoRepository;
        this.validacionClienteService = validacionClienteService;
    }

    public List<Cotizacion> listar() {
        return cotizacionRepository.findAll();
    }

    public Cotizacion obtener(Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cotización no encontrada con id: " + id));
    }

    @Transactional
    public Cotizacion crear(CotizacionRequest req) {
        validarRequest(req);

        Cotizacion cot = new Cotizacion();
        cot.setTipoDocumento(req.getTipoDocumento().trim().toUpperCase());
        cot.setNumeroDocumento(req.getNumeroDocumento().trim());
        cot.setNombreCliente(req.getNombreCliente().trim());
        cot.setTelefono(req.getTelefono().trim());
        cot.setCorreo(req.getCorreo().trim());
        cot.setDistrito(req.getDistrito().trim());
        cot.setFormaPago(validacionClienteService.normalizarFormaPago(req.getFormaPago()));
        cot.setFecha(LocalDateTime.now());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetalleRequest d : req.getDetalles()) {
            Moto moto = motoRepository.findById(d.getMotoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Motocicleta no encontrada con id: " + d.getMotoId()));
            int cantidad = d.getCantidad();
            if (moto.getStock() == null || moto.getStock() < cantidad) {
                throw new BadRequestException("Stock insuficiente para la motocicleta " + moto.getMarca() + " " + moto.getModelo()
                        + ". Disponible: " + (moto.getStock() == null ? 0 : moto.getStock()));
            }
            // descontar stock
            moto.setStock(moto.getStock() - cantidad);
            motoRepository.save(moto);

            DetalleCotizacion det = new DetalleCotizacion();
            det.setMoto(moto);
            det.setCantidad(cantidad);
            det.setPrecioUnitario(moto.getPrecioSoles());
            BigDecimal detSubtotal = moto.getPrecioSoles().multiply(BigDecimal.valueOf(cantidad));
            det.setSubtotal(detSubtotal);
            cot.addDetalle(det);
            subtotal = subtotal.add(detSubtotal);
        }

        BigDecimal igv = calcularIgv(subtotal);
        BigDecimal total = calcularTotal(subtotal, igv);
        cot.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        cot.setIgv(igv);
        cot.setTotal(total);

        return cotizacionRepository.save(cot);
    }

    @Transactional
    public void eliminar(Long id) {
        Cotizacion c = obtener(id);
        // devolver stock
        for (DetalleCotizacion d : c.getDetalles()) {
            Moto m = d.getMoto();
            if (m != null) {
                m.setStock((m.getStock() == null ? 0 : m.getStock()) + d.getCantidad());
                motoRepository.save(m);
            }
        }
        cotizacionRepository.delete(c);
    }

    public BigDecimal calcularIgv(BigDecimal subtotal) {
        BigDecimal base = subtotal == null ? BigDecimal.ZERO : subtotal;
        return base.multiply(IGV_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularTotal(BigDecimal subtotal, BigDecimal igv) {
        BigDecimal base = subtotal == null ? BigDecimal.ZERO : subtotal;
        BigDecimal impuesto = igv == null ? BigDecimal.ZERO : igv;
        return base.add(impuesto).setScale(2, RoundingMode.HALF_UP);
    }

    public void validarRequest(CotizacionRequest req) {
        if (req == null) throw new BadRequestException("La solicitud de cotización es obligatoria");
        validacionClienteService.validarTipoDocumento(req.getTipoDocumento());
        validacionClienteService.validarNumeroDocumento(req.getTipoDocumento(), req.getNumeroDocumento());
        validacionClienteService.validarTelefono(req.getTelefono());
        validacionClienteService.validarCorreo(req.getCorreo());
        validacionClienteService.validarFormaPago(req.getFormaPago());
        validacionClienteService.validarAceptaTerminos(req.getAceptaTerminos());
        if (req.getDetalles() == null || req.getDetalles().isEmpty()) {
            throw new BadRequestException("La cotización debe tener al menos un detalle");
        }
        for (DetalleRequest d : req.getDetalles()) {
            if (d.getMotoId() == null) throw new BadRequestException("Cada detalle debe indicar la motocicleta");
            if (d.getCantidad() == null || d.getCantidad() < 1) throw new BadRequestException("La cantidad debe ser al menos 1");
        }
    }
}
