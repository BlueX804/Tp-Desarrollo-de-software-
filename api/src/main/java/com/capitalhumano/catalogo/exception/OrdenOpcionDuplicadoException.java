package com.capitalhumano.catalogo.exception;

import com.capitalhumano.common.NegocioException;
import org.springframework.http.HttpStatus;

public class OrdenOpcionDuplicadoException extends NegocioException {
    public OrdenOpcionDuplicadoException(Long idPregunta, Integer orden) {
        super(HttpStatus.CONFLICT, "ORDEN_OPCION_DUPLICADO",
                "La pregunta " + idPregunta + " ya tiene una opción con orden " + orden + ".");
    }
}
