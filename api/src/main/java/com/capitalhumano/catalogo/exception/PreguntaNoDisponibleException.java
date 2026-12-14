package com.capitalhumano.catalogo.exception;

import com.capitalhumano.common.NegocioException;
import org.springframework.http.HttpStatus;

public class PreguntaNoDisponibleException extends NegocioException {
    public PreguntaNoDisponibleException(Long idPregunta) {
        super(HttpStatus.NOT_FOUND, "PREGUNTA_NO_DISPONIBLE",
                "La pregunta " + idPregunta + " no existe o está dada de baja.");
    }
}
