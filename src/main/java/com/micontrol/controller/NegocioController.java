package com.micontrol.controller;

import com.micontrol.dto.request.DatosNegocio;
import com.micontrol.dto.response.NegocioRespuesta;
import com.micontrol.service.NegocioService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/negocio")
public class NegocioController {
    private final NegocioService negocios;

    public NegocioController(NegocioService negocios) {
        this.negocios = negocios;
    }

    @GetMapping
    public NegocioRespuesta consultar(@AuthenticationPrincipal(expression = "username") String usuarioId) {
        return negocios.consultar(Long.valueOf(usuarioId));
    }

    @PutMapping
    public NegocioRespuesta actualizar(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                       @Valid @RequestBody DatosNegocio datos) {
        return negocios.actualizar(Long.valueOf(usuarioId), datos);
    }
}
