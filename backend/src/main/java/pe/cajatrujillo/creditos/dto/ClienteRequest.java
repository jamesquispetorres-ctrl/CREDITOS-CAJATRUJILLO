package pe.cajatrujillo.creditos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO de petición del CU02 Registrar cliente. */
public record ClienteRequest(
        @NotBlank(message = "El tipo de documento es obligatorio")
        @Pattern(regexp = "DNI|CE|RUC|PASAPORTE", message = "Tipo de documento no válido (DNI, CE, RUC o PASAPORTE)")
        String tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Pattern(regexp = "[A-Za-z0-9]{8,15}", message = "El número de documento debe tener entre 8 y 15 caracteres alfanuméricos")
        String numeroDocumento,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 60, message = "Los nombres no deben superar 60 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 60, message = "Los apellidos no deben superar 60 caracteres")
        String apellidos,

        @Pattern(regexp = "^$|[0-9]{7,15}", message = "El teléfono debe contener solo dígitos (7 a 15)")
        String telefono,

        @Email(message = "El correo electrónico no tiene un formato válido")
        @Size(max = 80, message = "El correo no debe superar 80 caracteres")
        String correo) {}
