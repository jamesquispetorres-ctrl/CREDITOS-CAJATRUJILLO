package pe.cajatrujillo.creditos.dao;

import pe.cajatrujillo.creditos.model.Evaluacion;

import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Patrón DAO: contrato de operaciones sobre la tabla "evaluacion". */
public interface EvaluacionDAO {
    int insertar(Evaluacion evaluacion);
    void actualizar(Evaluacion evaluacion);
    /** Devuelve la evaluación más reciente de la solicitud (si existe). */
    Optional<Evaluacion> buscarPorSolicitud(int idSolicitud);
    void registrarResultado(int idEvaluacion, int idAprobador, String resultado);
}
