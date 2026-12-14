package com.capitalhumano.cuestionario;

import java.time.LocalDateTime;

public record EstadoIngresoCuestionarioDTO(
        Long idCuestionario,
        String nombreCandidato,
        String apellidoCandidato,
        String puesto,
        String empresa,
        EstadoCuestionario estado,
        Integer duracionEnMinutos,
        LocalDateTime fechaHoraInicio,
        String instrucciones,
        BloqueCuestionarioDTO bloqueActual
) {}