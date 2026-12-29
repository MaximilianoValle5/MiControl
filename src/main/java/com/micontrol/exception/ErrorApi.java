package com.micontrol.exception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;

public record ErrorApi(LocalDateTime fechaHora, int estado, String codigo, String mensaje,
                       List<String> detalles, Map<String, String> campos) {
    public static ErrorApi de(HttpStatus estado, String codigo, String mensaje) {
        return new ErrorApi(LocalDateTime.now(), estado.value(), codigo, mensaje, List.of(), Map.of());
    }
}
