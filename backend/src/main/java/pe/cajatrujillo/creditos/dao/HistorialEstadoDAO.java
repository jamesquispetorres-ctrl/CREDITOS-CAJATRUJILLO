package pe.cajatrujillo.creditos.dao;

import pe.cajatrujillo.creditos.model.HistorialEstado;

import java.util.List;

/** CAPA DE ACCESO A DATOS – Patrón DAO: contrato de operaciones sobre la tabla "historial_estado". */
public interface HistorialEstadoDAO {
    int insertar(HistorialEstado historial);
    List<HistorialEstado> listarPorSolicitud(int idSolicitud);
}
