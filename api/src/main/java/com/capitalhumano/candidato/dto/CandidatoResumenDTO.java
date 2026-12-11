package com.capitalhumano.candidato.dto;

import com.capitalhumano.evaluacion.Candidato;
import java.time.LocalDate;


public record CandidatoResumenDTO(Long id, Long nroCandidato, String tipoDocumento,
        String nroDocumento, String nombre, String apellido, LocalDate fechaNacimiento,
        String genero, String email, String escolaridad, String nacionalidad) {
    public static CandidatoResumenDTO desde(Candidato c) {
        return new CandidatoResumenDTO(c.getId(), c.getNroCandidato(), c.getTipoDocumento().name(),
                c.getNroDocumento(), c.getNombre(), c.getApellido(), c.getFechaNacimiento(),
                c.getGenero() == null ? null : c.getGenero().name(), c.getEmail(),
                c.getEscolaridad(), c.getNacionalidad());
    }
}
