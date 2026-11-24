package pe.cajatrujillo.creditos.service;

import org.springframework.web.multipart.MultipartFile;
import pe.cajatrujillo.creditos.dto.CambioEstadoRequest;
import pe.cajatrujillo.creditos.dto.FiltroSolicitud;
import pe.cajatrujillo.creditos.dto.ResumenEstadoDTO;
import pe.cajatrujillo.creditos.dto.SolicitudDetalleDTO;
import pe.cajatrujillo.creditos.dto.SolicitudRequest;
import pe.cajatrujillo.creditos.model.Documento;
import pe.cajatrujillo.creditos.model.HistorialEstado;
import pe.cajatrujillo.creditos.model.SolicitudCredito;

import java.util.List;

/**
 * CAPA DE NEGOCIO: solicitudes de crédito.
 * CU04 Registrar solicitud, CU05 Consultar, CU06 Actualizar estado, CU09 Seguimiento.
 */
public interface SolicitudService {
    SolicitudCredito registrar(SolicitudRequest request, List<MultipartFile> archivos, List<String> tiposDocumento, int idUsuario);
    Documento adjuntarDocumento(int idSolicitud, MultipartFile archivo, String tipo);
    List<SolicitudCredito> listar(FiltroSolicitud filtro);
    SolicitudCredito obtener(int idSolicitud);
    SolicitudDetalleDTO obtenerDetalle(int idSolicitud);
    List<HistorialEstado> historial(int idSolicitud);
    SolicitudCredito cambiarEstado(int idSolicitud, CambioEstadoRequest request);
    List<ResumenEstadoDTO> resumenPorEstado();
    Documento obtenerDocumento(int idDocumento);
    List<String> tiposCredito();
}
