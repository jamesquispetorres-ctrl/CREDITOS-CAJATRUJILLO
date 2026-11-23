package pe.cajatrujillo.creditos.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cajatrujillo.creditos.dao.ClienteDAO;
import pe.cajatrujillo.creditos.dao.SolicitudCreditoDAO;
import pe.cajatrujillo.creditos.dto.ClienteRequest;
import pe.cajatrujillo.creditos.exception.NegocioException;
import pe.cajatrujillo.creditos.exception.RecursoNoEncontradoException;
import pe.cajatrujillo.creditos.model.Cliente;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.ClienteService;

import java.util.List;

/**
 * CAPA DE NEGOCIO – Implementación de ClienteService.
 * Aplica las reglas de negocio y delega la persistencia a los DAO (nunca usa SQL directamente).
 */
@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteDAO clienteDAO;
    private final SolicitudCreditoDAO solicitudDAO;

    public ClienteServiceImpl(ClienteDAO clienteDAO, SolicitudCreditoDAO solicitudDAO) {
        this.clienteDAO = clienteDAO;
        this.solicitudDAO = solicitudDAO;
    }

    @Override
    @Transactional
    public Cliente registrar(ClienteRequest r) {
        String tipo = r.tipoDocumento().trim().toUpperCase();
        String numero = r.numeroDocumento().trim();
        if ("DNI".equals(tipo) && !numero.matches("\\d{8}")) {
            throw new NegocioException("El DNI debe tener exactamente 8 dígitos.");
        }
        if ("RUC".equals(tipo) && !numero.matches("\\d{11}")) {
            throw new NegocioException("El RUC debe tener exactamente 11 dígitos.");
        }
        if (clienteDAO.existeDocumento(numero)) {
            throw new NegocioException("Ya existe un cliente registrado con el documento " + numero + ".", true);
        }
        Cliente c = new Cliente();
        c.setTipoDocumento(tipo);
        c.setNumeroDocumento(numero);
        c.setNombres(r.nombres().trim());
        c.setApellidos(r.apellidos().trim());
        c.setTelefono(vacioANull(r.telefono()));
        c.setCorreo(vacioANull(r.correo()));
        c.setIdCliente(clienteDAO.insertar(c));
        return c;
    }

    @Override
    public List<Cliente> buscar(String documento, String nombre) {
        if (documento != null && !documento.isBlank()) {
            return clienteDAO.buscarPorDocumento(documento.trim()).map(List::of).orElse(List.of());
        }
        if (nombre != null && !nombre.isBlank()) {
            return clienteDAO.buscarPorNombre(nombre);
        }
        return clienteDAO.listar();
    }

    @Override
    public Cliente obtener(int idCliente) {
        return clienteDAO.buscarPorId(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente con id " + idCliente + "."));
    }

    @Override
    public Cliente obtenerPorDocumento(String numeroDocumento) {
        return clienteDAO.buscarPorDocumento(numeroDocumento.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un cliente con el documento " + numeroDocumento + ". Regístrelo primero."));
    }

    @Override
    public List<SolicitudCredito> solicitudesDelCliente(int idCliente) {
        obtener(idCliente);
        return solicitudDAO.listarPorCliente(idCliente);
    }

    private static String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
