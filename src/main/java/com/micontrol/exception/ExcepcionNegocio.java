package com.micontrol.exception;

import org.springframework.http.HttpStatus;

public class ExcepcionNegocio extends RuntimeException {
    private final HttpStatus estado;
    private final String codigo;
    private final String campo;

    public ExcepcionNegocio(HttpStatus estado, String codigo, String mensaje, String campo) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
        this.campo = campo;
    }

    public static ExcepcionNegocio noEncontrado(String mensaje) {
        return new ExcepcionNegocio(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje, null);
    }

    public static ExcepcionNegocio invalido(String campo, String mensaje) {
        return new ExcepcionNegocio(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", mensaje, campo);
    }

    public static ExcepcionNegocio conflicto(String campo, String mensaje) {
        return new ExcepcionNegocio(HttpStatus.CONFLICT, "CONFLICTO", mensaje, campo);
    }

    public HttpStatus getEstado() { return estado; }
    public String getCodigo() { return codigo; }
    public String getCampo() { return campo; }
}
