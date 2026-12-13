package com.capitalhumano.pregunta;

import java.time.LocalDateTime;

/**
 * Una fila de la grilla del CU 20 (Competencia, Factor, Pregunta).
 * id y nombre se mantienen primero porque los usa también la pantalla de opciones (CU 24/29).
 */
public record PreguntaResumenDTO(
        Long id,
        String nombre,
        String texto,
        String nombreCompetencia,
        String nombreFactor,
        LocalDateTime fechaModificacion) {

    /** Debe llamarse dentro de una transacción: factor y competencia se cargan de forma LAZY. */
    public static PreguntaResumenDTO desde(Pregunta pregunta) {
        return new PreguntaResumenDTO(
                pregunta.getId(),
                pregunta.getNombre(),
                pregunta.getTexto(),
                pregunta.getFactor().getCompetencia().getNombre(),
                pregunta.getFactor().getNombre(),
                pregunta.getFechaModificacion());
    }
}
