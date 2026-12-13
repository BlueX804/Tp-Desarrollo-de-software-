package com.capitalhumano.cuestionario;

public record CuestionarioAccesoDTO(
        String claveIngreso,
        String estado,
        Integer duracionEnMinutos,
        Integer cantPreguntasPorBloque,
        String candidato) {
}
