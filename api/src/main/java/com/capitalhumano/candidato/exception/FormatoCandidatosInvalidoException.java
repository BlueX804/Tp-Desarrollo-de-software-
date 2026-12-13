package com.capitalhumano.candidato.exception;

import com.capitalhumano.common.NegocioException;
import org.springframework.http.HttpStatus;

public class FormatoCandidatosInvalidoException extends NegocioException {
    public FormatoCandidatosInvalidoException(String message) {
        super(HttpStatus.BAD_REQUEST, "FORMATO_CSV_INVALIDO", message);
    }

    public FormatoCandidatosInvalidoException(String message, Throwable cause) {
        super(HttpStatus.BAD_REQUEST, "FORMATO_CSV_INVALIDO", message);
        initCause(cause);
    }
}
