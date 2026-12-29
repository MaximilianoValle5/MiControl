package com.micontrol.controller;

import com.micontrol.dto.response.EstadisticaRespuesta;
import com.micontrol.enums.TipoMovimiento;
import com.micontrol.service.EstadisticaService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstadisticaController {
    private final EstadisticaService estadisticas;

    public EstadisticaController(EstadisticaService estadisticas) {
        this.estadisticas = estadisticas;
    }

    @GetMapping("/api/dashboard/resumen")
    public EstadisticaRespuesta.Resumen resumen(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                                @RequestParam(required = false) String mes) {
        return estadisticas.resumen(Long.valueOf(usuarioId), mes);
    }

    @GetMapping("/api/estadisticas/mensuales")
    public List<EstadisticaRespuesta.Mes> mensuales(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                                   @RequestParam(required = false) String desde,
                                                   @RequestParam(required = false) String hasta) {
        return estadisticas.mensuales(Long.valueOf(usuarioId), desde, hasta);
    }

    @GetMapping("/api/estadisticas/categorias")
    public List<EstadisticaRespuesta.Categoria> categorias(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                                          @RequestParam(required = false) String mes,
                                                          @RequestParam(defaultValue = "EGRESO") TipoMovimiento tipo) {
        return estadisticas.categorias(Long.valueOf(usuarioId), mes, tipo);
    }

    @GetMapping("/api/estadisticas/comparativa")
    public EstadisticaRespuesta.Comparativa comparativa(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                                         @RequestParam(required = false) String mes) {
        return estadisticas.comparativa(Long.valueOf(usuarioId), mes);
    }
}
