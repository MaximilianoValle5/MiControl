package com.micontrol.controller;

import com.micontrol.dto.request.DatosMovimiento;
import com.micontrol.dto.request.FiltrosMovimiento;
import com.micontrol.dto.response.MovimientoRespuesta;
import com.micontrol.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {
    private final MovimientoService movimientos;

    public MovimientoController(MovimientoService movimientos) {
        this.movimientos = movimientos;
    }

    @GetMapping
    public MovimientoRespuesta.Pagina listar(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                              @Valid @ModelAttribute FiltrosMovimiento filtros) {
        return movimientos.listar(Long.valueOf(usuarioId), filtros);
    }

    @GetMapping("/{id}")
    public MovimientoRespuesta consultar(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                         @PathVariable Long id) {
        return movimientos.consultar(Long.valueOf(usuarioId), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoRespuesta crear(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                      @Valid @RequestBody DatosMovimiento datos) {
        return movimientos.crear(Long.valueOf(usuarioId), datos);
    }

    @PutMapping("/{id}")
    public MovimientoRespuesta editar(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                       @PathVariable Long id, @Valid @RequestBody DatosMovimiento datos) {
        return movimientos.editar(Long.valueOf(usuarioId), id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void anular(@AuthenticationPrincipal(expression = "username") String usuarioId, @PathVariable Long id) {
        movimientos.anular(Long.valueOf(usuarioId), id);
    }
}
