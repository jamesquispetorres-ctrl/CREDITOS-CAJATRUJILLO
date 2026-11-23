package pe.cajatrujillo.creditos.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cajatrujillo.creditos.dao.EvaluacionDAO;
import pe.cajatrujillo.creditos.dao.HistorialEstadoDAO;
import pe.cajatrujillo.creditos.dao.SolicitudCreditoDAO;
import pe.cajatrujillo.creditos.dto.EvaluacionRequest;
import pe.cajatrujillo.creditos.dto.ResultadoRequest;
import pe.cajatrujillo.creditos.exception.NegocioException;
import pe.cajatrujillo.creditos.exception.RecursoNoEncontradoException;
import pe.cajatrujillo.creditos.model.EstadoSolicitud;
import pe.cajatrujillo.creditos.model.Evaluacion;
import pe.cajatrujillo.creditos.model.HistorialEstado;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.EvaluacionService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * CAPA DE NEGOCIO – Implementación de EvaluacionService.
 * CU07: el analista registra la evaluación (la solicitud pasa a "En evaluación" u "Observada").
 * CU08: el aprobador registra el resultado final (Aprobada / Rechazada).
 */
@Service
public class EvaluacionServiceImpl implements EvaluacionService {

    private final EvaluacionDAO evaluacionDAO;
    private final SolicitudCreditoDAO solicitudDAO;
    private final HistorialEstadoDAO historialDAO;

    public EvaluacionServiceImpl(EvaluacionDAO evaluacionDAO, SolicitudCreditoDAO solicitudDAO,
                                 HistorialEstadoDAO historialDAO) {
        this.evaluacionDAO = evaluacionDAO;
        this.solicitudDAO = solicitudDAO;
        this.historialDAO = historialDAO;
    }

    @Override
    @Transactional
    public Evaluacion registrarEvaluacion(EvaluacionRequest r, int idAnalista) {
        SolicitudCredito s = obtenerSolicitud(r.idSolicitud());
        if (EstadoSolicitud.esCerrado(s.getEstado())) {
            throw new NegocioException("La solicitud ya está " + s.getEstado() + " y no puede ser evaluada.", true);
        }
        String observaciones = r.observaciones() == null ? null : r.observaciones().trim();
        if (r.marcarObservada() && (observaciones == null || observaciones.isEmpty())) {
            throw new NegocioException("Para marcar la solicitud como Observada debe detallar las observaciones.");
        }

        // Una solicitud mantiene una evaluación vigente: si ya existe se actualiza, si no se crea.
        Evaluacion e = evaluacionDAO.buscarPorSolicitud(s.getIdSolicitud()).orElseGet(Evaluacion::new);
        e.setIdSolicitud(s.getIdSolicitud());
        e.setIdAnalista(idAnalista);
        e.setFechaEvaluacion(LocalDate.now());
        e.setCapacidadPago(r.capacidadPago());
        e.setObservaciones(observaciones);
        if (e.getIdEvaluacion() == null) {
            e.setIdEvaluacion(evaluacionDAO.insertar(e));
        } else {
            evaluacionDAO.actualizar(e);
        }

        String estadoActual = s.getEstado();
        if (!EstadoSolicitud.EN_EVALUACION.equals(estadoActual) && !(r.marcarObservada() && EstadoSolicitud.OBSERVADA.equals(estadoActual))) {
            cambiarEstado(s.getIdSolicitud(), EstadoSolicitud.EN_EVALUACION,
                    "Evaluación registrada por el analista. Capacidad de pago: S/ " + r.capacidadPago());
            estadoActual = EstadoSolicitud.EN_EVALUACION;
        }
        if (r.marcarObservada() && !EstadoSolicitud.OBSERVADA.equals(estadoActual)) {
            cambiarEstado(s.getIdSolicitud(), EstadoSolicitud.OBSERVADA, observaciones);
        }
        return evaluacionDAO.buscarPorSolicitud(s.getIdSolicitud()).orElse(e);
    }

    @Override
    @Transactional
    public SolicitudCredito registrarResultado(int idSolicitud, ResultadoRequest r, int idAprobador) {
        SolicitudCredito s = obtenerSolicitud(idSolicitud);
        if (EstadoSolicitud.esCerrado(s.getEstado())) {
            throw new NegocioException("La solicitud ya fue resuelta como " + s.getEstado() + ".", true);
        }
        Optional<Evaluacion> evaluacion = evaluacionDAO.buscarPorSolicitud(idSolicitud);
        if (evaluacion.isEmpty()) {
            throw new NegocioException("No se puede registrar el resultado: la solicitud no tiene una evaluación registrada.");
        }
        if (!EstadoSolicitud.EN_EVALUACION.equals(s.getEstado())) {
            throw new NegocioException("Solo se puede registrar el resultado de solicitudes 'En evaluación'. Estado actual: "
                    + s.getEstado() + ".");
        }
        String resultado = r.resultado().trim();
        String motivo = r.motivo() == null ? "" : r.motivo().trim();
        if (EstadoSolicitud.RECHAZADA.equals(resultado) && motivo.isEmpty()) {
            throw new NegocioException("El motivo del rechazo es obligatorio.");
        }
        if (!EstadoSolicitud.APROBADA.equals(resultado) && !EstadoSolicitud.RECHAZADA.equals(resultado)) {
            throw new NegocioException("El resultado debe ser Aprobada o Rechazada.");
        }

        evaluacionDAO.registrarResultado(evaluacion.get().getIdEvaluacion(), idAprobador, resultado);
        String comentario = motivo.isEmpty() ? "Crédito aprobado por el aprobador." : motivo;
        cambiarEstado(idSolicitud, resultado, comentario);
        s.setEstado(resultado);
        return s;
    }

    @Override
    public Evaluacion obtenerPorSolicitud(int idSolicitud) {
        obtenerSolicitud(idSolicitud);
        return evaluacionDAO.buscarPorSolicitud(idSolicitud)
                .orElseThrow(() -> new RecursoNoEncontradoException("La solicitud N° " + idSolicitud + " aún no tiene evaluación."));
    }

    private SolicitudCredito obtenerSolicitud(Integer idSolicitud) {
        return solicitudDAO.buscarPorId(idSolicitud)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la solicitud N° " + idSolicitud + "."));
    }

    /** Todo cambio de estado actualiza la solicitud y deja rastro en historial_estado. */
    private void cambiarEstado(int idSolicitud, String estado, String comentario) {
        solicitudDAO.actualizarEstado(idSolicitud, estado);
        String texto = comentario != null && comentario.length() > 250 ? comentario.substring(0, 250) : comentario;
        historialDAO.insertar(new HistorialEstado(idSolicitud, estado, LocalDateTime.now(), texto));
    }
}
