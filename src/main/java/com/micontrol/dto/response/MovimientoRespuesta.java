package com.micontrol.dto.response;

import com.micontrol.entity.Movimiento;
import com.micontrol.enums.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MovimientoRespuesta(Long id, TipoMovimiento tipo, BigDecimal importe, LocalDate fecha,
                                  String descripcion, Long categoriaId, String categoria,
                                  Long medioPagoId, String medioPago, boolean anulado) {
    public static MovimientoRespuesta desde(Movimiento movimiento) {
        return new MovimientoRespuesta(movimiento.getId(), movimiento.getTipo(), movimiento.getImporte(),
                movimiento.getFecha(), movimiento.getDescripcion(),
                movimiento.getCategoria().getId(), movimiento.getCategoria().getNombre(),
                movimiento.getMedioPago().getId(), movimiento.getMedioPago().getNombre(), movimiento.isAnulado());
    }

    public record Pagina(List<MovimientoRespuesta> movimientos, int pagina, int tamanio,
                         long totalMovimientos, int totalPaginas) {}
}
