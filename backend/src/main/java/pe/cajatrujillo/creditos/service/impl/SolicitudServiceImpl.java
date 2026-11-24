package pe.cajatrujillo.creditos.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pe.cajatrujillo.creditos.dao.ClienteDAO;
import pe.cajatrujillo.creditos.dao.DocumentoDAO;
import pe.cajatrujillo.creditos.dao.EvaluacionDAO;
import pe.cajatrujillo.creditos.dao.HistorialEstadoDAO;
import pe.cajatrujillo.creditos.dao.SolicitudCreditoDAO;
import pe.cajatrujillo.creditos.dto.CambioEstadoRequest;
import pe.cajatrujillo.creditos.dto.FiltroSolicitud;
import pe.cajatrujillo.creditos.dto.ResumenEstadoDTO;
import pe.cajatrujillo.creditos.dto.SolicitudDetalleDTO;
import pe.cajatrujillo.creditos.dto.SolicitudRequest;
import pe.cajatrujillo.creditos.exception.NegocioException;
import pe.cajatrujillo.creditos.exception.RecursoNoEncontradoException;
import pe.cajatrujillo.creditos.model.Cliente;
import pe.cajatrujillo.creditos.model.Documento;
import pe.cajatrujillo.creditos.model.EstadoSolicitud;
import pe.cajatrujillo.creditos.model.HistorialEstado;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.AlmacenamientoService;
import pe.cajatrujillo.creditos.service.SolicitudService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * CAPA DE NEGOCIO – Implementación de SolicitudService.
 * Contiene las reglas del ciclo de vida de la solicitud y registra el historial de cada cambio de estado.
 */
@Service
public class SolicitudServiceImpl implements SolicitudService {

    public static final List<String> TIPOS_CREDITO = List.of(
            "Crédito Personal", "Crédito MYPE", "Crédito Vehicular", "Crédito Hipotecario", "Crédito Agropecuario");

    private final SolicitudCreditoDAO solicitudDAO;
    private final ClienteDAO clienteDAO;
    private final DocumentoDAO documentoDAO;
    private final EvaluacionDAO evaluacionDAO;
    private final HistorialEstadoDAO historialDAO;
    private final AlmacenamientoService almacenamiento;

    public SolicitudServiceImpl(SolicitudCreditoDAO solicitudDAO, ClienteDAO clienteDAO, DocumentoDAO documentoDAO,
                                EvaluacionDAO evaluacionDAO, HistorialEstadoDAO historialDAO,
                                AlmacenamientoService almacenamiento) {
        this.solicitudDAO = solicitudDAO;
        this.clienteDAO = clienteDAO;
        this.documentoDAO = documentoDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.historialDAO = historialDAO;
        this.almacenamiento = almacenamiento;
    }

    /** CU04: registra la solicitud en estado "Registrada", su historial inicial y los documentos adjuntos. */
    @Override
    @Transactional
    public SolicitudCredito registrar(SolicitudRequest r, List<MultipartFile> archivos, List<String> tiposDocumento,
                                      int idUsuario) {
        Cliente cliente = clienteDAO.buscarPorId(r.idCliente())
                .orElseThrow(() -> new RecursoNoEncontradoException("El cliente seleccionado no existe."));
        if (!TIPOS_CREDITO.contains(r.tipoCredito())) {
            throw new NegocioException("Tipo de crédito no válido. Opciones: " + String.join(", ", TIPOS_CREDITO) + ".");
        }

        SolicitudCredito s = new SolicitudCredito();
        s.setIdCliente(cliente.getIdCliente());
        s.setIdUsuario(idUsuario);
        s.setFechaRegistro(LocalDate.now());
        s.setTipoCredito(r.tipoCredito());
        s.setMonto(r.monto());
        s.setPlazoMeses(r.plazoMeses());
        s.setEstado(EstadoSolicitud.REGISTRADA);
        int id = solicitudDAO.insertar(s);
        s.setIdSolicitud(id);

        registrarHistorial(id, EstadoSolicitud.REGISTRADA, "Solicitud registrada por el asesor.");

        if (archivos != null) {
            for (int i = 0; i < archivos.size(); i++) {
                MultipartFile archivo = archivos.get(i);
                if (archivo == null || archivo.isEmpty()) continue;
                String tipo = (tiposDocumento != null && i < tiposDocumento.size()) ? tiposDocumento.get(i) : "Otro";
                adjuntarDocumento(id, archivo, tipo);
            }
        }
        return solicitudDAO.buscarPorId(id).orElse(s);
    }

    @Override
    @Transactional
    public Documento adjuntarDocumento(int idSolicitud, MultipartFile archivo, String tipo) {
        SolicitudCredito s = obtener(idSolicitud);
        if (EstadoSolicitud.esCerrado(s.getEstado())) {
            throw new NegocioException("No se pueden adjuntar documentos a una solicitud cerrada.", true);
        }
        String nombreGuardado = almacenamiento.guardar(idSolicitud, archivo);
        Documento d = new Documento();
        d.setIdSolicitud(idSolicitud);
        d.setTipo(tipo == null || tipo.isBlank() ? "Otro" : recortar(tipo.trim(), 40));
        d.setNombreArchivo(nombreGuardado);
        d.setFechaCarga(LocalDate.now());
        d.setIdDocumento(documentoDAO.insertar(d));
        return d;
    }

    @Override
    public List<SolicitudCredito> listar(FiltroSolicitud filtro) {
        if (filtro != null && filtro.desde() != null && filtro.hasta() != null && filtro.desde().isAfter(filtro.hasta())) {
            throw new NegocioException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'.");
        }
        return solicitudDAO.listar(filtro == null ? FiltroSolicitud.vacio() : filtro);
    }

    @Override
    public SolicitudCredito obtener(int idSolicitud) {
        return solicitudDAO.buscarPorId(idSolicitud)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la solicitud N° " + idSolicitud + "."));
    }

    /** CU05 / CU09: detalle completo con documentos, evaluación e historial. */
    @Override
    public SolicitudDetalleDTO obtenerDetalle(int idSolicitud) {
        SolicitudCredito s = obtener(idSolicitud);
        Cliente cliente = clienteDAO.buscarPorId(s.getIdCliente()).orElse(null);
        return new SolicitudDetalleDTO(
                s,
                cliente,
                documentoDAO.listarPorSolicitud(idSolicitud),
                evaluacionDAO.buscarPorSolicitud(idSolicitud).orElse(null),
                historialDAO.listarPorSolicitud(idSolicitud),
                EstadoSolicitud.siguientesManuales(s.getEstado()));
    }

    @Override
    public List<HistorialEstado> historial(int idSolicitud) {
        obtener(idSolicitud);
        return historialDAO.listarPorSolicitud(idSolicitud);
    }

    /** CU06: solo permite transiciones válidas y nunca modifica una solicitud cerrada. */
    @Override
    @Transactional
    public SolicitudCredito cambiarEstado(int idSolicitud, CambioEstadoRequest r) {
        SolicitudCredito s = obtener(idSolicitud);
        String actual = s.getEstado();
        String nuevo = r.estado().trim();

        if (!EstadoSolicitud.esValido(nuevo)) {
            throw new NegocioException("El estado '" + nuevo + "' no es válido.");
        }
        if (EstadoSolicitud.esCerrado(actual)) {
            throw new NegocioException("La solicitud está " + actual + " (estado cerrado) y ya no admite cambios.", true);
        }
        if (actual.equals(nuevo)) {
            throw new NegocioException("La solicitud ya se encuentra en estado '" + actual + "'.");
        }
        if (EstadoSolicitud.esCerrado(nuevo)) {
            throw new NegocioException("Para aprobar o rechazar use la opción 'Registrar resultado' (rol Aprobador).");
        }
        if (!EstadoSolicitud.puedeCambiarManualmente(actual, nuevo)) {
            throw new NegocioException("No se permite cambiar de '" + actual + "' a '" + nuevo + "'. Estados permitidos: "
                    + String.join(", ", EstadoSolicitud.siguientesManuales(actual)) + ".");
        }
        solicitudDAO.actualizarEstado(idSolicitud, nuevo);
        registrarHistorial(idSolicitud, nuevo, r.comentario().trim());
        s.setEstado(nuevo);
        return s;
    }

    /** Totales por estado para el Dashboard (incluye estados con cero solicitudes). */
    @Override
    public List<ResumenEstadoDTO> resumenPorEstado() {
        Map<String, ResumenEstadoDTO> porEstado = solicitudDAO.resumenPorEstado(null, null).stream()
                .collect(Collectors.toMap(ResumenEstadoDTO::estado, Function.identity()));
        List<ResumenEstadoDTO> resultado = new ArrayList<>();
        for (String estado : EstadoSolicitud.TODOS) {
            resultado.add(porEstado.getOrDefault(estado, new ResumenEstadoDTO(estado, 0, BigDecimal.ZERO)));
        }
        return resultado;
    }

    @Override
    public Documento obtenerDocumento(int idDocumento) {
        return documentoDAO.buscarPorId(idDocumento)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el documento solicitado."));
    }

    @Override
    public List<String> tiposCredito() { return TIPOS_CREDITO; }

    private void registrarHistorial(int idSolicitud, String estado, String comentario) {
        historialDAO.insertar(new HistorialEstado(idSolicitud, estado, LocalDateTime.now(), recortar(comentario, 250)));
    }

    private static String recortar(String texto, int max) {
        return texto != null && texto.length() > max ? texto.substring(0, max) : texto;
    }
}
