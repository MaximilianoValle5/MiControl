package com.micontrol.repository;

import com.micontrol.entity.MedioPago;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedioPagoRepository extends JpaRepository<MedioPago, Long> {
    List<MedioPago> findByNegocioIdOrderByNombreAsc(Long negocioId);
    Optional<MedioPago> findByIdAndNegocioId(Long id, Long negocioId);
    Optional<MedioPago> findByNegocioIdAndNombreIgnoreCase(Long negocioId, String nombre);
}
