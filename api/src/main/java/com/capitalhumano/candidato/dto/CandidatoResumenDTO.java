package com.capitalhumano.candidato.dto;

import com.capitalhumano.evaluacion.Candidato;


public record CandidatoResumenDTO(Long id, Long nroCandidato, String tipoDocumento,
        String nroDocumento, String nombre, String apellido, String email) {
    public static CandidatoResumenDTO desde(Candidato c) {
        return new CandidatoResumenDTO(c.getId(), c.getNroCandidato(), c.getTipoDocumento().name(),
                c.getNroDocumento(), c.getNombre(), c.getApellido(), c.getEmail());
    }
}
