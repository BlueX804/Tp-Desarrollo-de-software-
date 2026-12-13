package com.capitalhumano.pregunta;

public record PreguntaResumenDTO(
        Long id,
        Long idFactor,
        String nombre,
        String texto,
        String descripcion,
        TipoPregunta tipo,
        Integer version) {
    public static PreguntaResumenDTO desde(Pregunta pregunta) {
        return new PreguntaResumenDTO(
                pregunta.getId(),
                pregunta.getFactor() == null ? null : pregunta.getFactor().getId(),
                pregunta.getNombre(),
                pregunta.getTexto(),
                pregunta.getDescripcion(),
                pregunta.getTipo(),
                pregunta.getVersion());
    }
}
