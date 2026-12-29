package com.micontrol.dto.request;

import com.micontrol.enums.TipoMovimiento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DatosMovimiento(
        @NotNull(message = "Selecciona el tipo de movimiento") TipoMovimiento tipo,
        @NotNull(message = "Ingresa el importe")
        @DecimalMin(value = "0", inclusive = false, message = "El importe debe ser mayor que cero")
        @Digits(integer = 12, fraction = 2, message = "El importe admite hasta 12 enteros y 2 decimales")
        BigDecimal importe,
        @NotNull(message = "Ingresa la fecha del movimiento") LocalDate fecha,
        @NotNull(message = "Selecciona una categoría")
        @Positive(message = "Selecciona una categoría válida") Long categoriaId,
        @NotNull(message = "Selecciona un medio de pago")
        @Positive(message = "Selecciona un medio de pago válido") Long medioPagoId,
        @Size(max = 300, message = "La descripción admite hasta 300 caracteres") String descripcion) {

    public DatosMovimiento {
        descripcion = descripcion == null || descripcion.isBlank() ? null : descripcion.strip();
    }
}
