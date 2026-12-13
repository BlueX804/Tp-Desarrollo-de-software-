package com.capitalhumano.reporte.dto;

import java.time.LocalDateTime;

/** Fila de las tablas del reporte de orden de mérito. {@code puntaje} y {@code fechaFin} son null si no hay dato. */
public record CandidatoResultadoDTO(String nombre, String apellido, String tipoDocumento, String nroDocumento,
                                    String nroCandidato, String estado, Double puntaje,
                                    LocalDateTime fechaInicio, LocalDateTime fechaFin, Integer cantidadAccesos) {
}
