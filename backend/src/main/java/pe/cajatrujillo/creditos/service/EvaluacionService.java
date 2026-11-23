package pe.cajatrujillo.creditos.service;

import pe.cajatrujillo.creditos.dto.EvaluacionRequest;
import pe.cajatrujillo.creditos.dto.ResultadoRequest;
import pe.cajatrujillo.creditos.model.Evaluacion;
import pe.cajatrujillo.creditos.model.SolicitudCredito;

/** CAPA DE NEGOCIO: CU07 Registrar evaluación (Analista) y CU08 Registrar resultado (Aprobador). */
public interface EvaluacionService {
    Evaluacion registrarEvaluacion(EvaluacionRequest request, int idAnalista);
    SolicitudCredito registrarResultado(int idSolicitud, ResultadoRequest request, int idAprobador);
    Evaluacion obtenerPorSolicitud(int idSolicitud);
}
