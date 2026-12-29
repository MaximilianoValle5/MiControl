package com.micontrol.dto.response;

import com.micontrol.entity.Negocio;
import java.math.BigDecimal;

public record NegocioRespuesta(Long id, String nombre, String descripcion, String moneda, BigDecimal saldoInicial) {
    public static NegocioRespuesta desde(Negocio negocio) {
        return new NegocioRespuesta(negocio.getId(), negocio.getNombre(), negocio.getDescripcion(),
                negocio.getMoneda(), negocio.getSaldoInicial());
    }
}
