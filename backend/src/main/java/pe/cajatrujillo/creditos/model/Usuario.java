package pe.cajatrujillo.creditos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

/** MODELO (MVC): representa la tabla "usuario". */
public class Usuario {
    private Integer idUsuario;
    private Integer idRol;
    private String nombreRol;      // dato de lectura (JOIN con rol)
    private String nombreUsuario;
    @JsonIgnore
    private String contrasena;     // hash BCrypt: nunca se envía al frontend
    private String nombres;
    private String apellidos;
    private String estado;

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public Integer getIdRol() { return idRol; }
    public void setIdRol(Integer idRol) { this.idRol = idRol; }
    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
