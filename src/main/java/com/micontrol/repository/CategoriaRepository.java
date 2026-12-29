package com.micontrol.repository;

import com.micontrol.entity.Categoria;
import com.micontrol.enums.TipoMovimiento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByNegocioIdOrderByTipoAscNombreAsc(Long negocioId);
    Optional<Categoria> findByIdAndNegocioId(Long id, Long negocioId);
    Optional<Categoria> findByNegocioIdAndNombreIgnoreCaseAndTipo(Long negocioId, String nombre, TipoMovimiento tipo);
}
