package pe.cajatrujillo.creditos.service.impl;

import org.springframework.stereotype.Service;
import pe.cajatrujillo.creditos.dao.SolicitudCreditoDAO;
import pe.cajatrujillo.creditos.dto.FiltroSolicitud;
import pe.cajatrujillo.creditos.dto.ResumenEstadoDTO;
import pe.cajatrujillo.creditos.exception.NegocioException;
import pe.cajatrujillo.creditos.model.EstadoSolicitud;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.ReporteService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** CAPA DE NEGOCIO – Implementación de ReporteService (CU10). */
@Service
public class ReporteServiceImpl implements ReporteService {

    private final SolicitudCreditoDAO solicitudDAO;

    public ReporteServiceImpl(SolicitudCreditoDAO solicitudDAO) { this.solicitudDAO = solicitudDAO; }

    @Override
    public List<ResumenEstadoDTO> resumenPorEstado(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        Map<String, ResumenEstadoDTO> datos = solicitudDAO.resumenPorEstado(desde, hasta).stream()
                .collect(Collectors.toMap(ResumenEstadoDTO::estado, Function.identity()));
        List<ResumenEstadoDTO> resultado = new ArrayList<>();
        for (String estado : EstadoSolicitud.TODOS) {
            resultado.add(datos.getOrDefault(estado, new ResumenEstadoDTO(estado, 0, BigDecimal.ZERO)));
        }
        return resultado;
    }

    @Override
    public List<SolicitudCredito> solicitudesPorRango(LocalDate desde, LocalDate hasta, String estado) {
        validarRango(desde, hasta);
        return solicitudDAO.listar(new FiltroSolicitud(estado, desde, hasta, null));
    }

    @Override
    public String generarCsv(LocalDate desde, LocalDate hasta, String estado) {
        StringBuilder sb = new StringBuilder("﻿"); // BOM para que Excel reconozca tildes
        sb.append("N° Solicitud;Fecha registro;Documento cliente;Cliente;Tipo de crédito;Monto (S/);Plazo (meses);Estado;Registrado por\n");
        for (SolicitudCredito s : solicitudesPorRango(desde, hasta, estado)) {
            sb.append(s.getIdSolicitud()).append(';')
              .append(s.getFechaRegistro()).append(';')
              .append(csv(s.getClienteDocumento())).append(';')
              .append(csv(s.getClienteNombre())).append(';')
              .append(csv(s.getTipoCredito())).append(';')
              .append(s.getMonto()).append(';')
              .append(s.getPlazoMeses()).append(';')
              .append(csv(s.getEstado())).append(';')
              .append(csv(s.getUsuarioNombre())).append('\n');
        }
        return sb.toString();
    }

    private static void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new NegocioException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'.");
        }
    }

    private static String csv(String valor) {
        if (valor == null) return "";
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
