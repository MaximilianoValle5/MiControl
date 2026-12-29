package com.micontrol.repository;

import com.micontrol.entity.Negocio;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface NegocioRepository extends JpaRepository<Negocio, Long> {
    Optional<Negocio> findByUsuarioIdAndUsuarioActivoTrue(Long usuarioId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from Negocio n where n.usuario.id = :usuarioId and n.usuario.activo = true")
    Optional<Negocio> buscarParaActualizar(Long usuarioId);
}
