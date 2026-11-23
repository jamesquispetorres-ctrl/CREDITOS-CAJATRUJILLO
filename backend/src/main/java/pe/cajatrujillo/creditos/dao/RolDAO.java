package pe.cajatrujillo.creditos.dao;

import pe.cajatrujillo.creditos.model.Rol;

import java.util.List;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Patrón DAO: contrato de operaciones sobre la tabla "rol". */
public interface RolDAO {
    List<Rol> listar();
    Optional<Rol> buscarPorId(int idRol);
}
