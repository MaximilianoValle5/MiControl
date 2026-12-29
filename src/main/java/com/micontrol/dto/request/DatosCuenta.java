package com.micontrol.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Locale;

public final class DatosCuenta {
    private DatosCuenta() {}

    public static String normalizarEmail(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    public record Perfil(
            @NotBlank(message = "Ingresa tu nombre")
            @Size(max = 100, message = "El nombre admite hasta 100 caracteres") String nombre,
            @NotBlank(message = "Ingresa tu correo")
            @Email(message = "Ingresa un correo válido")
            @Size(max = 150, message = "El correo admite hasta 150 caracteres") String email) {
        public Perfil { email = normalizarEmail(email); }
    }

    public record Registro(
            @Valid @NotNull(message = "Completa tus datos") Perfil perfil,
            @NotBlank(message = "Ingresa una contraseña")
            @Size(min = 8, max = 72, message = "Usa entre 8 y 72 caracteres") String contrasena,
            @Valid @NotNull(message = "Completa los datos del negocio") DatosNegocio negocio) {}

    public record Contrasena(
            @NotBlank(message = "Ingresa tu contraseña actual")
            @Size(max = 72, message = "La contraseña actual no es válida") String actual,
            @NotBlank(message = "Ingresa la nueva contraseña")
            @Size(min = 8, max = 72, message = "Usa entre 8 y 72 caracteres") String nueva) {}
}
