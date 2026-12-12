package com.capitalhumano.reporte.dao;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cuestionario de un candidato con todo lo necesario para el orden de mérito.
 *
 * @param puntajesPorCompetencia puntaje obtenido por cada competencia (clave: id de la competencia)
 */
public record CuestionarioResultado(Long id, String estado, Double puntajeTotal, LocalDateTime fechaInicio,
                                    LocalDateTime fechaFin, int cantidadAccesos, String nombre, String apellido,
                                    String tipoDocumento, String nroDocumento, Long nroCandidato,
                                    Map<Long, Double> puntajesPorCompetencia) {
}
