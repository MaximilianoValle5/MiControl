package com.micontrol.dto.response;

import com.micontrol.entity.Usuario;

public record UsuarioRespuesta(Long id, String nombre, String email) {
    public static UsuarioRespuesta desde(Usuario usuario) {
        return new UsuarioRespuesta(usuario.getId(), usuario.getNombre(), usuario.getEmail());
    }
}
