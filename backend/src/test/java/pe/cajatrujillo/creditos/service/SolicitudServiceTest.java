package pe.cajatrujillo.creditos.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.cajatrujillo.creditos.dao.ClienteDAO;
import pe.cajatrujillo.creditos.dao.DocumentoDAO;
import pe.cajatrujillo.creditos.dao.EvaluacionDAO;
import pe.cajatrujillo.creditos.dao.HistorialEstadoDAO;
import pe.cajatrujillo.creditos.dao.SolicitudCreditoDAO;
import pe.cajatrujillo.creditos.dto.CambioEstadoRequest;
import pe.cajatrujillo.creditos.dto.SolicitudRequest;
import pe.cajatrujillo.creditos.exception.NegocioException;
import pe.cajatrujillo.creditos.exception.RecursoNoEncontradoException;
import pe.cajatrujillo.creditos.model.Cliente;
import pe.cajatrujillo.creditos.model.EstadoSolicitud;
import pe.cajatrujillo.creditos.model.HistorialEstado;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.impl.SolicitudServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias de SolicitudServiceImpl: los DAO se simulan con Mockito (sin base de datos). */
@ExtendWith(MockitoExtension.class)
class SolicitudServiceTest {

    @Mock SolicitudCreditoDAO solicitudDAO;
    @Mock ClienteDAO clienteDAO;
    @Mock DocumentoDAO documentoDAO;
    @Mock EvaluacionDAO evaluacionDAO;
    @Mock HistorialEstadoDAO historialDAO;
    @Mock AlmacenamientoService almacenamiento;

    @InjectMocks SolicitudServiceImpl service;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setIdCliente(1);
        cliente.setNombres("Ana");
        cliente.setApellidos("Gutiérrez");
    }

    private SolicitudCredito solicitudEn(String estado) {
        SolicitudCredito s = new SolicitudCredito();
        s.setIdSolicitud(10);
        s.setIdCliente(1);
        s.setEstado(estado);
        s.setFechaRegistro(LocalDate.now());
        return s;
    }

    @Test
    @DisplayName("CU04: registra la solicitud en estado Registrada y guarda su historial inicial")
    void registrarSolicitudEstadoInicial() {
        when(clienteDAO.buscarPorId(1)).thenReturn(Optional.of(cliente));
        when(solicitudDAO.insertar(any())).thenReturn(10);
        when(solicitudDAO.buscarPorId(10)).thenReturn(Optional.empty());

        SolicitudCredito s = service.registrar(
                new SolicitudRequest(1, "Crédito Personal", new BigDecimal("5000"), 12), null, null, 7);

        assertThat(s.getIdSolicitud()).isEqualTo(10);
        assertThat(s.getEstado()).isEqualTo(EstadoSolicitud.REGISTRADA);
        assertThat(s.getIdUsuario()).isEqualTo(7);
        ArgumentCaptor<HistorialEstado> captor = ArgumentCaptor.forClass(HistorialEstado.class);
        verify(historialDAO).insertar(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoSolicitud.REGISTRADA);
    }

    @Test
    @DisplayName("CU04: falla si el cliente no existe")
    void registrarClienteInexistente() {
        when(clienteDAO.buscarPorId(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.registrar(
                new SolicitudRequest(99, "Crédito Personal", new BigDecimal("5000"), 12), null, null, 1))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(solicitudDAO, never()).insertar(any());
    }

    @Test
    @DisplayName("CU04: rechaza un tipo de crédito no válido")
    void registrarTipoCreditoInvalido() {
        when(clienteDAO.buscarPorId(1)).thenReturn(Optional.of(cliente));
        assertThatThrownBy(() -> service.registrar(
                new SolicitudRequest(1, "Crédito Lunar", new BigDecimal("5000"), 12), null, null, 1))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("Tipo de crédito no válido");
    }

    @Test
    @DisplayName("CU06: permite Registrada → En evaluación y registra historial con comentario")
    void cambioEstadoPermitido() {
        when(solicitudDAO.buscarPorId(10)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.REGISTRADA)));

        SolicitudCredito s = service.cambiarEstado(10, new CambioEstadoRequest(EstadoSolicitud.EN_EVALUACION, "Pasa a evaluación"));

        assertThat(s.getEstado()).isEqualTo(EstadoSolicitud.EN_EVALUACION);
        verify(solicitudDAO).actualizarEstado(10, EstadoSolicitud.EN_EVALUACION);
        ArgumentCaptor<HistorialEstado> captor = ArgumentCaptor.forClass(HistorialEstado.class);
        verify(historialDAO).insertar(captor.capture());
        assertThat(captor.getValue().getComentario()).isEqualTo("Pasa a evaluación");
        assertThat(captor.getValue().getFechaCambio()).isNotNull();
    }

    @Test
    @DisplayName("CU06: una solicitud Aprobada (cerrada) no puede cambiar de estado")
    void noCambiaEstadoCerrado() {
        when(solicitudDAO.buscarPorId(10)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.APROBADA)));

        assertThatThrownBy(() -> service.cambiarEstado(10, new CambioEstadoRequest(EstadoSolicitud.OBSERVADA, "x")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("cerrado");
        verify(solicitudDAO, never()).actualizarEstado(anyInt(), anyString());
        verify(historialDAO, never()).insertar(any());
    }

    @Test
    @DisplayName("CU06: una solicitud Rechazada (cerrada) tampoco admite cambios")
    void noCambiaEstadoRechazada() {
        when(solicitudDAO.buscarPorId(10)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.RECHAZADA)));
        assertThatThrownBy(() -> service.cambiarEstado(10, new CambioEstadoRequest(EstadoSolicitud.REGISTRADA, "x")))
                .isInstanceOf(NegocioException.class);
    }

    @Test
    @DisplayName("CU06: no se puede aprobar por cambio manual (solo con CU08)")
    void noApruebaManualmente() {
        when(solicitudDAO.buscarPorId(10)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.EN_EVALUACION)));
        assertThatThrownBy(() -> service.cambiarEstado(10, new CambioEstadoRequest(EstadoSolicitud.APROBADA, "x")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("Registrar resultado");
    }

    @Test
    @DisplayName("CU06: rechaza transiciones no permitidas (En evaluación → Registrada)")
    void transicionNoPermitida() {
        when(solicitudDAO.buscarPorId(10)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.EN_EVALUACION)));
        assertThatThrownBy(() -> service.cambiarEstado(10, new CambioEstadoRequest(EstadoSolicitud.REGISTRADA, "x")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("No se permite");
    }

    @Test
    @DisplayName("CU06: rechaza un estado inexistente y el mismo estado actual")
    void estadoInvalidoOIgual() {
        when(solicitudDAO.buscarPorId(10)).thenReturn(Optional.of(solicitudEn(EstadoSolicitud.REGISTRADA)));
        assertThatThrownBy(() -> service.cambiarEstado(10, new CambioEstadoRequest("Pagada", "x")))
                .isInstanceOf(NegocioException.class).hasMessageContaining("no es válido");
        assertThatThrownBy(() -> service.cambiarEstado(10, new CambioEstadoRequest(EstadoSolicitud.REGISTRADA, "x")))
                .isInstanceOf(NegocioException.class).hasMessageContaining("ya se encuentra");
    }
}
