package com.capitalhumano.cuestionario;

import java.time.LocalDateTime;
import java.util.List;
import com.capitalhumano.pregunta.TipoPregunta;

public record BloqueCuestionarioDTO(
        Long idCuestionario,
        EstadoCuestionario estado,
        Integer nroBloque,
        Integer totalBloques,
        Integer duracionEnMinutos,
        LocalDateTime fechaHoraInicio,
        List<PreguntaBloqueDTO> preguntas
) {
    public record PreguntaBloqueDTO(
            Long idItemPregunta,
            Integer ordenVisualizacion,
            String texto,
            String descripcion,
            TipoPregunta tipo,
            List<OpcionBloqueDTO> opciones
    ) {}

    public record OpcionBloqueDTO(
            Long idItemOpcion,
            Integer ordenVisualizacion,
            String texto,
            Boolean respondido
    ) {}
}