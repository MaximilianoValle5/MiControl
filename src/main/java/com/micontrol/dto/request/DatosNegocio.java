package com.micontrol.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Locale;

public record DatosNegocio(
        @NotBlank(message = "Ingresa un nombre para el negocio")
        @Size(max = 120, message = "El nombre admite hasta 120 caracteres") String nombre,
        @Size(max = 250, message = "La descripción admite hasta 250 caracteres") String descripcion,
        @Pattern(regexp = "[A-Z]{3}", message = "Ingresa una moneda de tres letras, como ARS")
        String moneda,
        @DecimalMin(value = "0", message = "El saldo inicial debe ser mayor o igual a cero")
        @Digits(integer = 12, fraction = 2, message = "El saldo admite hasta 12 enteros y 2 decimales")
        BigDecimal saldoInicial) {

    public DatosNegocio {
        moneda = moneda == null || moneda.isBlank() ? "ARS" : moneda.strip().toUpperCase(Locale.ROOT);
        saldoInicial = saldoInicial == null ? BigDecimal.ZERO : saldoInicial;
        descripcion = descripcion == null || descripcion.isBlank() ? null : descripcion.strip();
    }
}
