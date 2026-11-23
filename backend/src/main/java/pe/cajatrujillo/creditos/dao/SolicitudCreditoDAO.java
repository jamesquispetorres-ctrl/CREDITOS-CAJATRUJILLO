package pe.cajatrujillo.creditos.dao;

import pe.cajatrujillo.creditos.dto.FiltroSolicitud;
import pe.cajatrujillo.creditos.dto.ResumenEstadoDTO;
import pe.cajatrujillo.creditos.model.SolicitudCredito;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Patrón DAO: contrato de operaciones sobre la tabla "solicitud_credito". */
public interface SolicitudCreditoDAO {
    int insertar(SolicitudCredito solicitud);
    Optional<SolicitudCredito> buscarPorId(int idSolicitud);
    List<SolicitudCredito> listar(FiltroSolicitud filtro);
    List<SolicitudCredito> listarPorCliente(int idCliente);
    void actualizarEstado(int idSolicitud, String estado);
    List<ResumenEstadoDTO> resumenPorEstado(LocalDate desde, LocalDate hasta);
}
