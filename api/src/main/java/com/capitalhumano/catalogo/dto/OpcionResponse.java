package com.capitalhumano.catalogo.dto;

import com.capitalhumano.catalogo.Opcion;

public record OpcionResponse(
        Long id,
        Long idPregunta,
        Integer ordenVisualizacion,
        Integer ponderacion,
        String texto) {

    public static OpcionResponse desde(Opcion opcion) {
        return new OpcionResponse(opcion.getId(), opcion.getIdPregunta(),
                opcion.getOrdenVisualizacion(), opcion.getPonderacion(), opcion.getTexto());
    }
}
