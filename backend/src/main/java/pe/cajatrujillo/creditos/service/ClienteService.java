package pe.cajatrujillo.creditos.service;

import pe.cajatrujillo.creditos.dto.ClienteRequest;
import pe.cajatrujillo.creditos.model.Cliente;
import pe.cajatrujillo.creditos.model.SolicitudCredito;

import java.util.List;

/** CAPA DE NEGOCIO: casos de uso CU02 Registrar cliente y CU03 Consultar cliente. */
public interface ClienteService {
    Cliente registrar(ClienteRequest request);
    List<Cliente> buscar(String documento, String nombre);
    Cliente obtener(int idCliente);
    Cliente obtenerPorDocumento(String numeroDocumento);
    List<SolicitudCredito> solicitudesDelCliente(int idCliente);
}
