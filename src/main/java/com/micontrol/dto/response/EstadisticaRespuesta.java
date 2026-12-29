package com.micontrol.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.util.List;

public final class EstadisticaRespuesta {
    private EstadisticaRespuesta() {}

    public record Mes(String mes,
                      @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal ingresos,
                      @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal egresos,
                      @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal balancePeriodo) {
        public Mes(String mes, BigDecimal ingresos, BigDecimal egresos) {
            this(mes, ingresos, egresos, ingresos.subtract(egresos));
        }
    }

    public record Comparativa(Mes actual, Mes anterior, BigDecimal variacionIngresos, BigDecimal variacionEgresos) {}

    public record Categoria(Long categoriaId, String nombre,
                            @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal total, BigDecimal porcentaje) {}

    public record Resumen(Mes periodo,
                          @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal saldoAcumuladoEstimado,
                          String moneda, Comparativa comparativa, List<MovimientoRespuesta> recientes) {}
}
