package com.micontrol.repository;

import com.micontrol.entity.Movimiento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.domain.Specification;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long>, JpaSpecificationExecutor<Movimiento> {
    @Override
    @EntityGraph(attributePaths = {"categoria", "medioPago"})
    Page<Movimiento> findAll(Specification<Movimiento> filtro, Pageable paginacion);

    @EntityGraph(attributePaths = {"categoria", "medioPago"})
    Optional<Movimiento> findByIdAndNegocioId(Long id, Long negocioId);

    @EntityGraph(attributePaths = {"categoria", "medioPago"})
    List<Movimiento> findTop5ByNegocioIdAndAnuladoFalseOrderByFechaDescIdDesc(Long negocioId);

    boolean existsByNegocioIdAndCategoriaId(Long negocioId, Long categoriaId);
}
