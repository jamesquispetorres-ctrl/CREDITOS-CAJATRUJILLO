package pe.cajatrujillo.creditos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO de petición del CU11 Gestionar usuarios.
 * La contraseña es obligatoria al crear y opcional al editar (si viene vacía no se cambia).
 */
public record UsuarioRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Pattern(regexp = "[A-Za-z0-9._]{4,30}", message = "El usuario debe tener de 4 a 30 caracteres (letras, números, punto o guion bajo)")
        String nombreUsuario,

        @Size(max = 60, message = "La contraseña no debe superar 60 caracteres")
        String contrasena,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 60, message = "Los nombres no deben superar 60 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 60, message = "Los apellidos no deben superar 60 caracteres")
        String apellidos,

        @NotNull(message = "El rol es obligatorio")
        Integer idRol,

        @Pattern(regexp = "ACTIVO|INACTIVO", message = "El estado debe ser ACTIVO o INACTIVO")
        String estado) {}
