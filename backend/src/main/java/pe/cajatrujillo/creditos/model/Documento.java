package pe.cajatrujillo.creditos.model;

import java.time.LocalDate;

/** MODELO (MVC): representa la tabla "documento" (metadatos del archivo guardado en uploads/). */
public class Documento {
    private Integer idDocumento;
    private Integer idSolicitud;
    private String tipo;
    private String nombreArchivo;
    private LocalDate fechaCarga;

    public Integer getIdDocumento() { return idDocumento; }
    public void setIdDocumento(Integer idDocumento) { this.idDocumento = idDocumento; }
    public Integer getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Integer idSolicitud) { this.idSolicitud = idSolicitud; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public LocalDate getFechaCarga() { return fechaCarga; }
    public void setFechaCarga(LocalDate fechaCarga) { this.fechaCarga = fechaCarga; }
}
