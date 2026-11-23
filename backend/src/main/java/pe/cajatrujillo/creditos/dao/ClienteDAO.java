package pe.cajatrujillo.creditos.dao;

import pe.cajatrujillo.creditos.model.Cliente;

import java.util.List;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Patrón DAO: contrato de operaciones sobre la tabla "cliente". */
public interface ClienteDAO {
    int insertar(Cliente cliente);
    Optional<Cliente> buscarPorId(int idCliente);
    Optional<Cliente> buscarPorDocumento(String numeroDocumento);
    List<Cliente> buscarPorNombre(String texto);
    List<Cliente> listar();
    boolean existeDocumento(String numeroDocumento);
}
