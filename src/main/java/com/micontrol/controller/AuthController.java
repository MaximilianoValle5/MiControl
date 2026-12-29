package com.micontrol.controller;

import com.micontrol.dto.request.DatosCuenta;
import com.micontrol.dto.response.UsuarioRespuesta;
import com.micontrol.service.RegistroService;
import com.micontrol.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final RegistroService registro;
    private final UsuarioService usuarios;

    public AuthController(RegistroService registro, UsuarioService usuarios) {
        this.registro = registro;
        this.usuarios = usuarios;
    }

    @GetMapping("/csrf")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void csrf(CsrfToken token) {
        // Spring emite la cookie al resolver el token; JS la devuelve en X-XSRF-TOKEN.
        token.getToken();
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioRespuesta registrar(@Valid @RequestBody DatosCuenta.Registro datos) {
        return registro.registrar(datos);
    }

    @GetMapping("/yo")
    public UsuarioRespuesta yo(@AuthenticationPrincipal(expression = "username") String usuarioId) {
        return usuarios.consultar(Long.valueOf(usuarioId));
    }
}
