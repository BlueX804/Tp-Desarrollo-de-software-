package com.capitalhumano.puesto;

import java.util.List;

/** Un puesto con sus características (competencias y ponderaciones). Respuesta del alta. */
public record PuestoDetalleDTO(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Long idEmpresa,
        String nombreEmpresa,
        List<Caracteristica> caracteristicas) {

    public record Caracteristica(Long idCompetencia, String codigoCompetencia, String nombreCompetencia,
                                 Integer ponderacionRequerida) {
    }

    /** Debe llamarse dentro de una transacción: empresa y competencias se cargan de forma LAZY. */
    public static PuestoDetalleDTO desde(Puesto p) {
        List<Caracteristica> caracteristicas = p.getCompetencias().stream()
                .map(cp -> new Caracteristica(cp.getCompetencia().getId(), cp.getCompetencia().getCodigo(),
                        cp.getCompetencia().getNombre(), cp.getPonderacionRequerida()))
                .toList();
        return new PuestoDetalleDTO(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(),
                p.getEmpresa().getId(), p.getEmpresa().getNombre(), caracteristicas);
    }
}
