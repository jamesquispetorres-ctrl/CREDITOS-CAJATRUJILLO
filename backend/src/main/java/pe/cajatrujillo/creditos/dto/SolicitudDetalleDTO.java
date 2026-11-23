package pe.cajatrujillo.creditos.dto;

import pe.cajatrujillo.creditos.model.Cliente;
import pe.cajatrujillo.creditos.model.Documento;
import pe.cajatrujillo.creditos.model.Evaluacion;
import pe.cajatrujillo.creditos.model.HistorialEstado;
import pe.cajatrujillo.creditos.model.SolicitudCredito;

import java.util.List;

/** DTO de respuesta del detalle / seguimiento de una solicitud (CU05 y CU09). */
public record SolicitudDetalleDTO(
        SolicitudCredito solicitud,
        Cliente cliente,
        List<Documento> documentos,
        Evaluacion evaluacion,
        List<HistorialEstado> historial,
        List<String> estadosPermitidos) {}
