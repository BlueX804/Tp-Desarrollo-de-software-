package com.capitalhumano.pregunta;

import java.util.List;

/** Una pregunta completa: lo que muestra la pantalla de modificación (CU 22) y devuelven el alta y la modificación. */
public record PreguntaDetalleDTO(
        Long id,
        Long idCompetencia,
        String nombreCompetencia,
        Long idFactor,
        String nombreFactor,
        String nombre,
        String texto,
        String descripcion,
        TipoPregunta tipo,
        List<OpcionPreguntaDTO> opciones) {

    /** Debe llamarse dentro de una transacción: factor, competencia y opciones se cargan de forma LAZY. */
    public static PreguntaDetalleDTO desde(Pregunta pregunta) {
        var factor = pregunta.getFactor();
        var competencia = factor.getCompetencia();
        return new PreguntaDetalleDTO(
                pregunta.getId(),
                competencia.getId(),
                competencia.getNombre(),
                factor.getId(),
                factor.getNombre(),
                pregunta.getNombre(),
                pregunta.getTexto(),
                pregunta.getDescripcion(),
                pregunta.getTipo(),
                pregunta.getOpciones().stream().map(OpcionPreguntaDTO::desde).toList());
    }
}
