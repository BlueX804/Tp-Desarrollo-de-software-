package com.capitalhumano.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ErrorDTO> manejarNegocio(NegocioException excepcion) {
        return ResponseEntity.status(excepcion.getStatus())
                .body(new ErrorDTO(excepcion.getCodigo(), excepcion.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> manejarValidacion(MethodArgumentNotValidException excepcion) {
        var detalles = excepcion.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest()
                .body(new ErrorDTO("DATOS_INVALIDOS",
                        "No se pudo completar la solicitud porque hay datos faltantes o necesitan una corrección.",
                        detalles));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorDTO> manejarAutenticacion(AuthenticationException excepcion) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorDTO("CREDENCIALES_INVALIDAS",
                        "No se pudo iniciar la sesión con los datos recibidos. Revisá usuario y contraseña."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> manejarErrorInesperado(Exception excepcion) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorDTO("ERROR_INTERNO",
                        "No se pudo completar la operación por una condición inesperada del servidor. Revisá los datos cargados y reintentá."));
    }
}
