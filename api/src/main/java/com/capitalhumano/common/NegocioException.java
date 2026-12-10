package com.capitalhumano.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;

/** Error de regla de negocio convertido por el handler global a ErrorDTO. */
@Getter
public class NegocioException extends RuntimeException {

    @NonNull
    private final HttpStatus status;
    private final String codigo;

    public NegocioException(@NonNull HttpStatus status, String codigo, String mensaje) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
    }

    @NonNull
    public HttpStatus getStatus() {
        return status;
    }
}
