package pe.cajatrujillo.creditos.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** MODELO (MVC): representa la tabla "evaluacion". */
public class Evaluacion {
    private Integer idEvaluacion;
    private Integer idSolicitud;
    private Integer idAnalista;
    private Integer idAprobador;
    private LocalDate fechaEvaluacion;
    private BigDecimal capacidadPago;
    private String resultado;
    private String observaciones;
    // Datos de lectura (JOIN con usuario)
    private String analistaNombre;
    private String aprobadorNombre;

    public Integer getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(Integer idEvaluacion) { this.idEvaluacion = idEvaluacion; }
    public Integer getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Integer idSolicitud) { this.idSolicitud = idSolicitud; }
    public Integer getIdAnalista() { return idAnalista; }
    public void setIdAnalista(Integer idAnalista) { this.idAnalista = idAnalista; }
    public Integer getIdAprobador() { return idAprobador; }
    public void setIdAprobador(Integer idAprobador) { this.idAprobador = idAprobador; }
    public LocalDate getFechaEvaluacion() { return fechaEvaluacion; }
    public void setFechaEvaluacion(LocalDate fechaEvaluacion) { this.fechaEvaluacion = fechaEvaluacion; }
    public BigDecimal getCapacidadPago() { return capacidadPago; }
    public void setCapacidadPago(BigDecimal capacidadPago) { this.capacidadPago = capacidadPago; }
    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getAnalistaNombre() { return analistaNombre; }
    public void setAnalistaNombre(String analistaNombre) { this.analistaNombre = analistaNombre; }
    public String getAprobadorNombre() { return aprobadorNombre; }
    public void setAprobadorNombre(String aprobadorNombre) { this.aprobadorNombre = aprobadorNombre; }
}
