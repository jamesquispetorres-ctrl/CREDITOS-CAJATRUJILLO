package pe.cajatrujillo.creditos.dao;

import pe.cajatrujillo.creditos.model.Documento;

import java.util.List;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Patrón DAO: contrato de operaciones sobre la tabla "documento". */
public interface DocumentoDAO {
    int insertar(Documento documento);
    Optional<Documento> buscarPorId(int idDocumento);
    List<Documento> listarPorSolicitud(int idSolicitud);
}
