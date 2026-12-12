package com.capitalhumano.reporte.dto;

import java.time.LocalDate;

/** Opción del modal "Seleccione una o todas las evaluaciones" (fecha - candidatos - completadas). */
public record EvaluacionOrdenMeritoDTO(Long id, String codigo, LocalDate fechaCreacion, long candidatos,
                                       long evaluacionesCompletadas) {
}
