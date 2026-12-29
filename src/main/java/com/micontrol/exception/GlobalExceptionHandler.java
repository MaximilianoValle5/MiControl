package com.micontrol.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ExcepcionNegocio.class)
    public ResponseEntity<ErrorApi> negocio(ExcepcionNegocio error) {
        Map<String, String> campos = error.getCampo() == null
                ? Map.of() : Map.of(error.getCampo(), error.getMessage());
        return respuesta(error.getEstado(), error.getCodigo(), error.getMessage(), campos);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> validacion(MethodArgumentNotValidException error) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError campo : error.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(campo.getField(),
                    campo.isBindingFailure() ? "El valor indicado no es válido" : campo.getDefaultMessage());
        }
        return respuesta(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", "Revisa los datos ingresados", campos);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorApi> parametro(MethodArgumentTypeMismatchException error) {
        return respuesta(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", "Revisa los filtros ingresados",
                Map.of(error.getName(), "El valor indicado no es válido"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorApi> cuerpoInvalido(HttpMessageNotReadableException error) {
        Map<String, String> campos = Map.of();
        if (error.getCause() instanceof JsonMappingException mapeo) {
            String campo = mapeo.getPath().stream().map(JsonMappingException.Reference::getFieldName)
                    .filter(Objects::nonNull).collect(Collectors.joining("."));
            if (!campo.isEmpty()) {
                campos = Map.of(campo, "El valor indicado no es válido");
            }
        }
        return respuesta(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS",
                "Revisa el formato de los datos ingresados", campos);
    }

    @ExceptionHandler(ServletRequestBindingException.class)
    public ResponseEntity<ErrorApi> parametroRequerido() {
        return respuesta(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", "Revisa los parametros ingresados", Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorApi> metodoInvalido(HttpRequestMethodNotSupportedException error) {
        HttpStatus estado = HttpStatus.METHOD_NOT_ALLOWED;
        return ResponseEntity.status(estado).headers(error.getHeaders())
                .body(ErrorApi.de(estado, "METODO_INVALIDO", "La ruta no admite esta operación"));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorApi> medioInvalido() {
        return respuesta(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "FORMATO_INVALIDO",
                "El formato de la solicitud no es compatible", Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApi> integridad() {
        return respuesta(HttpStatus.CONFLICT, "CONFLICTO",
                "Hay un registro duplicado o relacionado. Revisa los datos e intenta nuevamente", Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorApi> noEncontrado() {
        return respuesta(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "La ruta solicitada no existe", Map.of());
    }

    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ErrorApi> solicitud(ErrorResponseException error) {
        HttpStatus estado = HttpStatus.valueOf(error.getStatusCode().value());
        return respuesta(estado, "SOLICITUD_INVALIDA", "No se pudo procesar la solicitud", Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApi> inesperado(Exception error) {
        log.error("Error procesando una solicitud: {}", error.getClass().getSimpleName());
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO",
                "Ocurrió un error inesperado. Intenta nuevamente", Map.of());
    }

    private ResponseEntity<ErrorApi> respuesta(HttpStatus estado, String codigo, String mensaje,
                                               Map<String, String> campos) {
        return ResponseEntity.status(estado).body(new ErrorApi(LocalDateTime.now(), estado.value(),
                codigo, mensaje, List.copyOf(campos.values()), campos));
    }
}
