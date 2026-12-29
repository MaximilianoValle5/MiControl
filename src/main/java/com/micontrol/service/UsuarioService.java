package com.micontrol.service;

import com.micontrol.dto.request.DatosCuenta;
import com.micontrol.dto.response.UsuarioRespuesta;
import com.micontrol.entity.Usuario;
import com.micontrol.exception.ExcepcionNegocio;
import com.micontrol.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder codificador) {
        this.usuarios = usuarios;
        this.codificador = codificador;
    }

    @Transactional(readOnly = true)
    public UsuarioRespuesta consultar(Long usuarioId) {
        return UsuarioRespuesta.desde(usuarios.findByIdAndActivoTrue(usuarioId).orElseThrow(this::sinSesion));
    }

    @Transactional
    public UsuarioRespuesta actualizarPerfil(Long usuarioId, DatosCuenta.Perfil datos) {
        Usuario usuario = paraActualizar(usuarioId);
        if (!usuario.getEmail().equals(datos.email())) {
            validarCorreoDisponible(datos.email(), "email");
        }
        usuario.actualizarPerfil(datos.nombre().strip(), datos.email());
        return UsuarioRespuesta.desde(usuario);
    }

    @Transactional
    public void cambiarContrasena(Long usuarioId, DatosCuenta.Contrasena datos) {
        Usuario usuario = paraActualizar(usuarioId);
        if (!codificador.matches(datos.actual(), usuario.getPasswordHash())) {
            throw ExcepcionNegocio.invalido("actual", "La contraseña actual no es correcta");
        }
        usuario.actualizarContrasena(codificarContrasena(datos.nueva(), "nueva"));
    }

    void validarCorreoDisponible(String email, String campo) {
        if (usuarios.existsByEmail(email)) {
            throw ExcepcionNegocio.conflicto(campo, "Ese correo ya está registrado");
        }
    }

    String codificarContrasena(String contrasena, String campo) {
        // BCrypt limita la contrasena por bytes, no por cantidad de caracteres.
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw ExcepcionNegocio.invalido(campo, "La contraseña supera el límite de 72 bytes");
        }
        return codificador.encode(contrasena);
    }

    private Usuario paraActualizar(Long usuarioId) {
        return usuarios.buscarActivoParaActualizar(usuarioId).orElseThrow(this::sinSesion);
    }

    private ExcepcionNegocio sinSesion() {
        return new ExcepcionNegocio(HttpStatus.UNAUTHORIZED, "SIN_SESION", "Inicia sesión para continuar", null);
    }
}
