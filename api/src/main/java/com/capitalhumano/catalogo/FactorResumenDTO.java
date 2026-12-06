package com.capitalhumano.catalogo;

/** Lo que la API devuelve de un factor: en listados y como respuesta del alta. */
public record FactorResumenDTO(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Integer nroOrden,
        Long idCompetencia,
        String nombreCompetencia) {

    /** Debe llamarse dentro de una transacción: la competencia se carga de forma LAZY. */
    public static FactorResumenDTO desde(Factor f) {
        return new FactorResumenDTO(f.getId(), f.getCodigo(), f.getNombre(), f.getDescripcion(),
                f.getNroOrden(), f.getCompetencia().getId(), f.getCompetencia().getNombre());
    }
}
