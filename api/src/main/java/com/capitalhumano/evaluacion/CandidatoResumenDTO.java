package com.capitalhumano.evaluacion;

import com.capitalhumano.common.TipoDocumento;

public record CandidatoResumenDTO(
        Long id,
        Long nroCandidato,
        TipoDocumento tipoDocumento,
        String nroDocumento,
        String nombre,
        String apellido,
        String email
) {
    public static CandidatoResumenDTO desdeEntidad(Candidato c) {
        return new CandidatoResumenDTO(
                c.getId(),
                c.getNroCandidato(),
                c.getTipoDocumento(),
                c.getNroDocumento(),
                c.getNombre(),
                c.getApellido(),
                c.getEmail()
        );
    }
}