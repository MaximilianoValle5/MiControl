package com.micontrol.dto.response;

import com.micontrol.enums.TipoMovimiento;

public final class CatalogoRespuesta {
    private CatalogoRespuesta() {}

    public record Categoria(Long id, String nombre, TipoMovimiento tipo, boolean activa, boolean predeterminada) {
        public static Categoria desde(com.micontrol.entity.Categoria categoria) {
            return new Categoria(categoria.getId(), categoria.getNombre(), categoria.getTipo(),
                    categoria.isActiva(), categoria.isPredeterminada());
        }
    }

    public record MedioPago(Long id, String nombre, boolean activo, boolean predeterminado) {
        public static MedioPago desde(com.micontrol.entity.MedioPago medio) {
            return new MedioPago(medio.getId(), medio.getNombre(), medio.isActivo(), medio.isPredeterminado());
        }
    }
}
