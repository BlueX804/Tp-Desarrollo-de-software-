package com.capitalhumano.candidato.exception;

import com.capitalhumano.common.NegocioException;
import org.springframework.http.HttpStatus;

public class ArchivoCandidatosVacioException extends NegocioException {
    public ArchivoCandidatosVacioException() {
        super(HttpStatus.BAD_REQUEST, "ARCHIVO_VACIO", "El archivo CSV no contiene candidatos.");
    }
}
