package pe.cajatrujillo.creditos.model;

import java.time.LocalDateTime;

/** MODELO (MVC): representa la tabla "historial_estado" (trazabilidad de cada cambio de estado). */
public class HistorialEstado {
    private Integer idHistorial;
    private Integer idSolicitud;
    private String estado;
    private LocalDateTime fechaCambio;
    private String comentario;

    public HistorialEstado() {}
    public HistorialEstado(Integer idSolicitud, String estado, LocalDateTime fechaCambio, String comentario) {
        this.idSolicitud = idSolicitud;
        this.estado = estado;
        this.fechaCambio = fechaCambio;
        this.comentario = comentario;
    }

    public Integer getIdHistorial() { return idHistorial; }
    public void setIdHistorial(Integer idHistorial) { this.idHistorial = idHistorial; }
    public Integer getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Integer idSolicitud) { this.idSolicitud = idSolicitud; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaCambio() { return fechaCambio; }
    public void setFechaCambio(LocalDateTime fechaCambio) { this.fechaCambio = fechaCambio; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
}
