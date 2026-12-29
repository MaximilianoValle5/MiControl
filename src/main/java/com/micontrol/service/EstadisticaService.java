package com.micontrol.service;

import com.micontrol.dto.response.EstadisticaRespuesta;
import com.micontrol.dto.response.EstadisticaRespuesta.Mes;
import com.micontrol.dto.response.MovimientoRespuesta;
import com.micontrol.entity.Negocio;
import com.micontrol.enums.TipoMovimiento;
import com.micontrol.exception.ExcepcionNegocio;
import com.micontrol.repository.EstadisticaRepository;
import com.micontrol.repository.MovimientoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstadisticaService {
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final int LIMITE_MESES = 120;

    private final EstadisticaRepository estadisticas;
    private final MovimientoRepository movimientos;
    private final NegocioService negocios;

    public EstadisticaService(EstadisticaRepository estadisticas, MovimientoRepository movimientos,
                              NegocioService negocios) {
        this.estadisticas = estadisticas;
        this.movimientos = movimientos;
        this.negocios = negocios;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public EstadisticaRespuesta.Resumen resumen(Long usuarioId, String mes) {
        YearMonth periodo = leerMes(mes, "mes");
        Negocio negocio = negocios.propio(usuarioId);
        EstadisticaRespuesta.Comparativa comparativa = comparar(negocio.getId(), periodo);

        Map<TipoMovimiento, BigDecimal> acumulados = new EnumMap<>(TipoMovimiento.class);
        estadisticas.totalesAcumulados(negocio.getId()).forEach(total -> acumulados.put(total.getTipo(), total.getTotal()));
        BigDecimal saldo = negocio.getSaldoInicial().add(total(acumulados, TipoMovimiento.INGRESO))
                .subtract(total(acumulados, TipoMovimiento.EGRESO));
        List<MovimientoRespuesta> recientes = movimientos.findTop5ByNegocioIdAndAnuladoFalseOrderByFechaDescIdDesc(
                negocio.getId()).stream().map(MovimientoRespuesta::desde).toList();

        return new EstadisticaRespuesta.Resumen(comparativa.actual(), saldo, negocio.getMoneda(), comparativa, recientes);
    }

    @Transactional(readOnly = true)
    public List<Mes> mensuales(Long usuarioId, String desde, String hasta) {
        YearMonth fin = leerMes(hasta, "hasta");
        YearMonth inicio = desde == null ? ultimosSeis(fin) : leerMes(desde, "desde");
        long meses = ChronoUnit.MONTHS.between(inicio, fin) + 1;
        if (meses < 1 || meses > LIMITE_MESES) {
            throw ExcepcionNegocio.invalido("hasta", "El período debe ser de 1 a 120 meses");
        }
        return serie(negocios.propio(usuarioId).getId(), inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<EstadisticaRespuesta.Categoria> categorias(Long usuarioId, String mes, TipoMovimiento tipo) {
        YearMonth periodo = leerMes(mes, "mes");
        List<EstadisticaRepository.TotalCategoria> categorias = estadisticas.totalesPorCategoria(
                negocios.propio(usuarioId).getId(), tipo, periodo.atDay(1), periodo.atEndOfMonth());
        BigDecimal total = categorias.stream().map(EstadisticaRepository.TotalCategoria::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return categorias.stream().map(categoria -> new EstadisticaRespuesta.Categoria(categoria.getCategoriaId(),
                categoria.getNombre(), categoria.getTotal(), porcentaje(categoria.getTotal(), total))).toList();
    }

    @Transactional(readOnly = true)
    public EstadisticaRespuesta.Comparativa comparativa(Long usuarioId, String mes) {
        return comparar(negocios.propio(usuarioId).getId(), leerMes(mes, "mes"));
    }

    private EstadisticaRespuesta.Comparativa comparar(Long negocioId, YearMonth periodo) {
        YearMonth mesAnterior = periodo.minusMonths(1);
        boolean tieneMesAnterior = mesAnterior.getYear() >= 1;
        List<Mes> serie = serie(negocioId, tieneMesAnterior ? mesAnterior : periodo, periodo);
        Mes anterior = tieneMesAnterior ? serie.get(0) : null;
        Mes actual = serie.get(serie.size() - 1);
        BigDecimal variacionIngresos = anterior == null ? null : variacion(actual.ingresos(), anterior.ingresos());
        BigDecimal variacionEgresos = anterior == null ? null : variacion(actual.egresos(), anterior.egresos());
        return new EstadisticaRespuesta.Comparativa(actual, anterior, variacionIngresos, variacionEgresos);
    }

    private List<Mes> serie(Long negocioId, YearMonth inicio, YearMonth fin) {
        Map<YearMonth, Map<TipoMovimiento, BigDecimal>> agrupados = new HashMap<>();
        for (EstadisticaRepository.TotalMes fila : estadisticas.totalesMensuales(negocioId, inicio.atDay(1), fin.atEndOfMonth())) {
            agrupados.computeIfAbsent(YearMonth.from(fila.getInicioMes()), mes -> new EnumMap<>(TipoMovimiento.class))
                    .put(TipoMovimiento.valueOf(fila.getTipo()), fila.getTotal());
        }
        List<Mes> meses = new ArrayList<>();
        // Los meses sin movimientos mantienen su lugar en la serie.
        for (YearMonth mes = inicio; !mes.isAfter(fin); mes = mes.plusMonths(1)) {
            Map<TipoMovimiento, BigDecimal> importes = agrupados.getOrDefault(mes, Map.of());
            meses.add(new Mes(mes.toString(), total(importes, TipoMovimiento.INGRESO), total(importes, TipoMovimiento.EGRESO)));
        }
        return meses;
    }

    private BigDecimal total(Map<TipoMovimiento, BigDecimal> importes, TipoMovimiento tipo) {
        return importes.getOrDefault(tipo, BigDecimal.ZERO);
    }

    private YearMonth ultimosSeis(YearMonth fin) {
        YearMonth inicio = fin.minusMonths(5);
        return inicio.getYear() < 1 ? YearMonth.of(1, 1) : inicio;
    }

    private YearMonth leerMes(String valor, String campo) {
        if (valor == null) {
            return YearMonth.now();
        }
        try {
            if (valor.matches("[0-9]{4}-[0-9]{2}")) {
                YearMonth mes = YearMonth.parse(valor);
                if (mes.getYear() > 0) {
                    return mes;
                }
            }
        } catch (DateTimeParseException error) {
            // El formato y el numero de mes tienen el mismo mensaje de validacion.
        }
        throw ExcepcionNegocio.invalido(campo, "Ingresa un mes válido con el formato AAAA-MM");
    }

    private BigDecimal variacion(BigDecimal actual, BigDecimal anterior) {
        return anterior.signum() == 0 ? null : porcentaje(actual.subtract(anterior), anterior);
    }

    private BigDecimal porcentaje(BigDecimal parte, BigDecimal total) {
        return parte.multiply(CIEN).divide(total, 2, RoundingMode.HALF_UP);
    }
}
