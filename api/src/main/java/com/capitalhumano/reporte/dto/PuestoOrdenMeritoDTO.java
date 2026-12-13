package com.capitalhumano.reporte.dto;

/**
 * Fila de la grilla de CU 28. {@code candidatos} cuenta los cuestionarios asignados en todas las
 * evaluaciones del puesto y {@code evaluacionesCompletadas} los que están en estado COMPLETADO.
 */
public record PuestoOrdenMeritoDTO(Long id, String codigo, String nombre, Long idEmpresa, String empresa,
                                   long candidatos, long evaluacionesCompletadas) {
}
