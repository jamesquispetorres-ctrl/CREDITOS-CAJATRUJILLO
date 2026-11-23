package pe.cajatrujillo.creditos.dto;

/** DTO de respuesta del login: token JWT y datos básicos del usuario para armar el menú por rol. */
public record LoginResponse(String token, Integer idUsuario, String nombreUsuario, String nombres,
                            String apellidos, String rol) {}
