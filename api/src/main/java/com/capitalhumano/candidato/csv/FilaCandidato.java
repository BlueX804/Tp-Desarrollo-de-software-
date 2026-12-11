package com.capitalhumano.candidato.csv;

public record FilaCandidato(
        long numeroFila,
        String nroCandidato,
        String tipoDocumento,
        String nroDocumento,
        String nombre,
        String apellido,
        String fechaNacimiento,
        String genero,
        String email,
        String escolaridad,
        String nacionalidad) {
}
