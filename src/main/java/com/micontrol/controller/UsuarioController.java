package com.micontrol.controller;

import com.micontrol.dto.request.DatosCuenta;
import com.micontrol.dto.response.UsuarioRespuesta;
import com.micontrol.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @PutMapping("/perfil")
    public UsuarioRespuesta actualizarPerfil(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                             @Valid @RequestBody DatosCuenta.Perfil datos) {
        return usuarios.actualizarPerfil(Long.valueOf(usuarioId), datos);
    }

    @PutMapping("/contrasena")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarContrasena(@AuthenticationPrincipal(expression = "username") String usuarioId,
                                  @Valid @RequestBody DatosCuenta.Contrasena datos) {
        usuarios.cambiarContrasena(Long.valueOf(usuarioId), datos);
    }
}
