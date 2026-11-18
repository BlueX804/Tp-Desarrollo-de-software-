package com.capitalhumano.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Error de regla de negocio. Los servicios la lanzan y el handler global la convierte en ErrorDTO. */
@Getter
public class NegocioException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    public NegocioException(HttpStatus status, String codigo, String mensaje) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
    }
}
