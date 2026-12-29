package com.micontrol.repository;

import com.micontrol.entity.Movimiento;
import com.micontrol.enums.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface EstadisticaRepository extends Repository<Movimiento, Long> {
    interface TotalTipo {
        TipoMovimiento getTipo();
        BigDecimal getTotal();
    }

    interface TotalMes {
        LocalDate getInicioMes();
        String getTipo();
        BigDecimal getTotal();
    }

    interface TotalCategoria {
        Long getCategoriaId();
        String getNombre();
        BigDecimal getTotal();
    }

    @Query("""
            select m.tipo as tipo, sum(m.importe) as total from Movimiento m
            where m.negocio.id = :negocioId and m.anulado = false
            group by m.tipo
            """)
    List<TotalTipo> totalesAcumulados(Long negocioId);

    @Query(value = """
            select cast(date_trunc('month', cast(fecha as timestamp)) as date) as "inicioMes", tipo, sum(importe) as total
            from movimientos
            where negocio_id = :negocioId and not anulado and fecha between :desde and :hasta
            group by 1, tipo
            order by 1, tipo
            """, nativeQuery = true)
    List<TotalMes> totalesMensuales(Long negocioId, LocalDate desde, LocalDate hasta);

    @Query("""
            select c.id as categoriaId, c.nombre as nombre, sum(m.importe) as total
            from Movimiento m join m.categoria c
            where m.negocio.id = :negocioId and m.anulado = false
            and m.tipo = :tipo and m.fecha between :desde and :hasta
            group by c.id, c.nombre
            order by sum(m.importe) desc, c.nombre, c.id
            """)
    List<TotalCategoria> totalesPorCategoria(Long negocioId, TipoMovimiento tipo, LocalDate desde, LocalDate hasta);
}
