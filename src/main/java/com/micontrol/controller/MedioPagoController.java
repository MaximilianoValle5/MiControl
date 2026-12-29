package com.micontrol.controller;

import com.micontrol.dto.request.DatosCatalogo;
import com.micontrol.dto.response.CatalogoRespuesta;
import com.micontrol.service.CatalogoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medios-pago")
public class MedioPagoController {
    private final CatalogoService catalogos;

    public MedioPagoController(CatalogoService catalogos) {
        this.catalogos = catalogos;
    }

    @GetMapping
    public List<CatalogoRespuesta.MedioPago> listar(@AuthenticationPrincipal(expression = "username") String usuarioId) {
        return catalogos.listarMedios(Long.valueOf(usuarioId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CatalogoRespuesta.MedioPago crear(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                              @Valid @RequestBody DatosCatalogo.MedioPago datos) {
        return catalogos.crearMedio(Long.valueOf(usuarioId), datos);
    }

    @PutMapping("/{id}")
    public CatalogoRespuesta.MedioPago editar(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                               @PathVariable Long id, @Valid @RequestBody DatosCatalogo.MedioPago datos) {
        return catalogos.editarMedio(Long.valueOf(usuarioId), id, datos);
    }

    @PatchMapping("/{id}/estado")
    public CatalogoRespuesta.MedioPago estado(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                               @PathVariable Long id, @Valid @RequestBody DatosCatalogo.Estado datos) {
        return catalogos.estadoMedio(Long.valueOf(usuarioId), id, datos.activo());
    }
}
