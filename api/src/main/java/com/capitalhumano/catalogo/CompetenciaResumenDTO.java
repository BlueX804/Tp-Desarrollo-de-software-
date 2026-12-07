package com.capitalhumano.catalogo;

/** Lo que la API devuelve de una competencia: en listados y como respuesta del alta. */
public record CompetenciaResumenDTO(Long id, String codigo, String nombre, String descripcion, TipoCompetencia tipo) {

    public static CompetenciaResumenDTO desde(Competencia c) {
        return new CompetenciaResumenDTO(c.getId(), c.getCodigo(), c.getNombre(), c.getDescripcion(), c.getTipo());
    }
}
