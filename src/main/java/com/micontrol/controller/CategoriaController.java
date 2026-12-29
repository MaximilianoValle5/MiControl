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
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CatalogoService catalogos;

    public CategoriaController(CatalogoService catalogos) {
        this.catalogos = catalogos;
    }

    @GetMapping
    public List<CatalogoRespuesta.Categoria> listar(@AuthenticationPrincipal(expression = "username") String usuarioId) {
        return catalogos.listarCategorias(Long.valueOf(usuarioId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CatalogoRespuesta.Categoria crear(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                              @Valid @RequestBody DatosCatalogo.Categoria datos) {
        return catalogos.crearCategoria(Long.valueOf(usuarioId), datos);
    }

    @PutMapping("/{id}")
    public CatalogoRespuesta.Categoria editar(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                               @PathVariable Long id, @Valid @RequestBody DatosCatalogo.Categoria datos) {
        return catalogos.editarCategoria(Long.valueOf(usuarioId), id, datos);
    }

    @PatchMapping("/{id}/estado")
    public CatalogoRespuesta.Categoria estado(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                               @PathVariable Long id, @Valid @RequestBody DatosCatalogo.Estado datos) {
        return catalogos.estadoCategoria(Long.valueOf(usuarioId), id, datos.activo());
    }
}
