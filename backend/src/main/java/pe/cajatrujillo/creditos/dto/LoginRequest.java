package pe.cajatrujillo.creditos.dto;

import jakarta.validation.constraints.NotBlank;

/** DTO de petición del CU01 Autenticar usuario. */
public record LoginRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio") String nombreUsuario,
        @NotBlank(message = "La contraseña es obligatoria") String contrasena) {}
