package com.micontrol.dto.request;

import com.micontrol.enums.TipoMovimiento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class DatosCatalogo {
    private DatosCatalogo() {}

    public record Categoria(
            @NotBlank(message = "Ingresa un nombre")
            @Size(max = 80, message = "El nombre admite hasta 80 caracteres") String nombre,
            @NotNull(message = "Selecciona el tipo de categoría") TipoMovimiento tipo) {}

    public record MedioPago(
            @NotBlank(message = "Ingresa un nombre")
            @Size(max = 60, message = "El nombre admite hasta 60 caracteres") String nombre) {}

    public record Estado(@NotNull(message = "Indica si el elemento queda activo") Boolean activo) {}
}
