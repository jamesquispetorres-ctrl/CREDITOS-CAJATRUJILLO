package pe.cajatrujillo.creditos.service;

import pe.cajatrujillo.creditos.dto.ResumenEstadoDTO;
import pe.cajatrujillo.creditos.model.SolicitudCredito;

import java.time.LocalDate;
import java.util.List;

/** CAPA DE NEGOCIO: CU10 Generar reportes (por estado y por rango de fechas). */
public interface ReporteService {
    List<ResumenEstadoDTO> resumenPorEstado(LocalDate desde, LocalDate hasta);
    List<SolicitudCredito> solicitudesPorRango(LocalDate desde, LocalDate hasta, String estado);
    String generarCsv(LocalDate desde, LocalDate hasta, String estado);
}
