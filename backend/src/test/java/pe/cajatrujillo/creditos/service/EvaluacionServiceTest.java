package pe.cajatrujillo.creditos.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.cajatrujillo.creditos.dao.EvaluacionDAO;
import pe.cajatrujillo.creditos.dao.HistorialEstadoDAO;
import pe.cajatrujillo.creditos.dao.SolicitudCreditoDAO;
import pe.cajatrujillo.creditos.dto.EvaluacionRequest;
import pe.cajatrujillo.creditos.dto.ResultadoRequest;
import pe.cajatrujillo.creditos.exception.NegocioException;
import pe.cajatrujillo.creditos.model.EstadoSolicitud;
import pe.cajatrujillo.creditos.model.Evaluacion;
import pe.cajatrujillo.creditos.model.HistorialEstado;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.impl.EvaluacionServiceImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias de EvaluacionServiceImpl (CU07 y CU08): reglas de estado con DAO simulados. */
@ExtendWith(MockitoExtension.class)
class EvaluacionServiceTest {

    @Mock EvaluacionDAO evaluacionDAO;
    @Mock SolicitudCreditoDAO solicitudDAO;
    @Mock HistorialEstadoDAO historialDAO;

    @InjectMocks EvaluacionServiceImpl service;

    private SolicitudCredito solicitudEn(String estado) {
        SolicitudCredito s = new SolicitudCredito();
        s.setIdSolicitud(5);
        s.setEstado(estado);
        return s;
    }

    private Evaluacion evaluacionExistente() {
        Evaluacion e = new Evaluacion();
        e.setIdEvaluacion(3);
        e.setIdSolicitud(5);
        return e;
    }

    // ---------------------- CU07 Registrar evaluación ----------------------

    @Test
    @DisplayName("CU07: la evaluación de una solicitud Registrada la pasa a En evaluación")
    void evaluacionCambiaAEnEvaluacion() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.REGISTRADA)));
        when(evaluacionDAO.buscarPorSolicitud(5)).thenReturn(Optional.empty());
        when(evaluacionDAO.insertar(any())).thenReturn(3);

        service.registrarEvaluacion(new EvaluacionRequest(5, new BigDecimal("1500"), "Ingresos estables", false), 2);

        verify(evaluacionDAO).insertar(any(Evaluacion.class));
        verify(solicitudDAO).actualizarEstado(5, EstadoSolicitud.EN_EVALUACION);
        verify(historialDAO, times(1)).insertar(any(HistorialEstado.class));
    }

    @Test
    @DisplayName("CU07: marcar Observada desde Registrada pasa por En evaluación y luego a Observada")
    void evaluacionMarcaObservada() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.REGISTRADA)));
        when(evaluacionDAO.buscarPorSolicitud(5)).thenReturn(Optional.empty());
        when(evaluacionDAO.insertar(any())).thenReturn(3);

        service.registrarEvaluacion(new EvaluacionRequest(5, new BigDecimal("400"), "Falta boleta de pago", true), 2);

        var orden = inOrder(solicitudDAO);
        orden.verify(solicitudDAO).actualizarEstado(5, EstadoSolicitud.EN_EVALUACION);
        orden.verify(solicitudDAO).actualizarEstado(5, EstadoSolicitud.OBSERVADA);
        ArgumentCaptor<HistorialEstado> captor = ArgumentCaptor.forClass(HistorialEstado.class);
        verify(historialDAO, times(2)).insertar(captor.capture());
        List<HistorialEstado> historial = captor.getAllValues();
        assertThat(historial.get(1).getEstado()).isEqualTo(EstadoSolicitud.OBSERVADA);
        assertThat(historial.get(1).getComentario()).isEqualTo("Falta boleta de pago");
    }

    @Test
    @DisplayName("CU07: marcar Observada exige observaciones")
    void observadaSinObservaciones() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.EN_EVALUACION)));
        assertThatThrownBy(() -> service.registrarEvaluacion(new EvaluacionRequest(5, BigDecimal.TEN, "  ", true), 2))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("observaciones");
        verify(evaluacionDAO, never()).insertar(any());
    }

    @Test
    @DisplayName("CU07: no se evalúa una solicitud cerrada")
    void noEvaluaCerrada() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.RECHAZADA)));
        assertThatThrownBy(() -> service.registrarEvaluacion(new EvaluacionRequest(5, BigDecimal.TEN, "x", false), 2))
                .isInstanceOf(NegocioException.class);
        verify(evaluacionDAO, never()).insertar(any());
        verify(solicitudDAO, never()).actualizarEstado(anyInt(), anyString());
    }

    @Test
    @DisplayName("CU07: si ya existe evaluación se actualiza en lugar de crear otra")
    void actualizaEvaluacionExistente() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.EN_EVALUACION)));
        when(evaluacionDAO.buscarPorSolicitud(5)).thenReturn(Optional.of(evaluacionExistente()));

        service.registrarEvaluacion(new EvaluacionRequest(5, new BigDecimal("2000"), "Actualizada", false), 2);

        verify(evaluacionDAO).actualizar(any(Evaluacion.class));
        verify(evaluacionDAO, never()).insertar(any());
        verify(solicitudDAO, never()).actualizarEstado(anyInt(), anyString()); // ya estaba En evaluación
    }

    // ---------------------- CU08 Registrar resultado ----------------------

    @Test
    @DisplayName("CU08: no permite registrar resultado si no hay evaluación")
    void resultadoSinEvaluacion() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.EN_EVALUACION)));
        when(evaluacionDAO.buscarPorSolicitud(5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrarResultado(5, new ResultadoRequest("Aprobada", null), 3))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("no tiene una evaluación");
        verify(solicitudDAO, never()).actualizarEstado(anyInt(), anyString());
    }

    @Test
    @DisplayName("CU08: el rechazo exige motivo")
    void rechazoSinMotivo() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.EN_EVALUACION)));
        when(evaluacionDAO.buscarPorSolicitud(5)).thenReturn(Optional.of(evaluacionExistente()));

        assertThatThrownBy(() -> service.registrarResultado(5, new ResultadoRequest("Rechazada", "   "), 3))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("motivo");
        verify(evaluacionDAO, never()).registrarResultado(anyInt(), anyInt(), anyString());
    }

    @Test
    @DisplayName("CU08: rechazo con motivo cierra la solicitud y guarda el motivo en el historial")
    void rechazoConMotivo() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.EN_EVALUACION)));
        when(evaluacionDAO.buscarPorSolicitud(5)).thenReturn(Optional.of(evaluacionExistente()));

        SolicitudCredito s = service.registrarResultado(5, new ResultadoRequest("Rechazada", "Sobreendeudamiento"), 3);

        assertThat(s.getEstado()).isEqualTo(EstadoSolicitud.RECHAZADA);
        verify(evaluacionDAO).registrarResultado(3, 3, "Rechazada");
        verify(solicitudDAO).actualizarEstado(5, EstadoSolicitud.RECHAZADA);
        ArgumentCaptor<HistorialEstado> captor = ArgumentCaptor.forClass(HistorialEstado.class);
        verify(historialDAO).insertar(captor.capture());
        assertThat(captor.getValue().getComentario()).isEqualTo("Sobreendeudamiento");
    }

    @Test
    @DisplayName("CU08: aprobación sin motivo es válida")
    void aprobacion() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.EN_EVALUACION)));
        when(evaluacionDAO.buscarPorSolicitud(5)).thenReturn(Optional.of(evaluacionExistente()));

        SolicitudCredito s = service.registrarResultado(5, new ResultadoRequest("Aprobada", null), 3);

        assertThat(s.getEstado()).isEqualTo(EstadoSolicitud.APROBADA);
        verify(solicitudDAO).actualizarEstado(5, EstadoSolicitud.APROBADA);
    }

    @Test
    @DisplayName("CU08: no se puede resolver una solicitud ya cerrada")
    void resultadoSobreCerrada() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.APROBADA)));
        assertThatThrownBy(() -> service.registrarResultado(5, new ResultadoRequest("Rechazada", "x"), 3))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("ya fue resuelta");
    }

    @Test
    @DisplayName("CU08: una solicitud Observada no puede resolverse hasta volver a En evaluación")
    void resultadoSobreObservada() {
        when(solicitudDAO.buscarPorId(5)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.OBSERVADA)));
        when(evaluacionDAO.buscarPorSolicitud(5)).thenReturn(Optional.of(evaluacionExistente()));
        assertThatThrownBy(() -> service.registrarResultado(5, new ResultadoRequest("Aprobada", null), 3))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("En evaluación");
    }
}
