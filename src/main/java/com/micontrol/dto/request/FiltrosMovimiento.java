package com.micontrol.dto.request;

import com.micontrol.enums.TipoMovimiento;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record FiltrosMovimiento(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        TipoMovimiento tipo,
        @Positive(message = "Selecciona una categoría válida") Long categoriaId,
        @Positive(message = "Selecciona un medio de pago válido") Long medioPagoId,
        @Size(max = 300, message = "La búsqueda admite hasta 300 caracteres") String descripcion,
        @Min(value = 0, message = "La página debe ser mayor o igual a cero")
        @Max(value = 1000000, message = "La página supera el límite permitido") Integer pagina,
        @Min(value = 1, message = "La página debe admitir al menos un movimiento")
        @Max(value = 100, message = "La página admite hasta 100 movimientos") Integer tamanio) {

    public FiltrosMovimiento {
        descripcion = descripcion == null || descripcion.isBlank() ? null : descripcion.strip();
        pagina = pagina == null ? 0 : pagina;
        tamanio = tamanio == null ? 20 : tamanio;
    }
}
