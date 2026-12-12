package com.capitalhumano.pregunta;

public record PreguntaResumenDTO(Long id, String nombre) {
    public static PreguntaResumenDTO desde(Pregunta pregunta) {
        return new PreguntaResumenDTO(pregunta.getId(), pregunta.getNombre());
    }
}
