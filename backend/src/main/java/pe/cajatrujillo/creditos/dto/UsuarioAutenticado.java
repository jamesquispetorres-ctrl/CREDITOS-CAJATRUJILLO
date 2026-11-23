package pe.cajatrujillo.creditos.dto;

/** Datos del usuario que viene en el token JWT (principal de Spring Security). */
public record UsuarioAutenticado(Integer idUsuario, String nombreUsuario, String rol) {}
