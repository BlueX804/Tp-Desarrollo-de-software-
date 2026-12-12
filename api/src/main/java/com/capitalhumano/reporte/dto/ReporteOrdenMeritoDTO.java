package com.capitalhumano.reporte.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Resultado del CU 28.
 * <ul>
 *   <li>{@code candidatosDentroDeOrden}: completaron y cumplen los mínimos; ordenados por puntaje (mayor a menor).</li>
 *   <li>{@code candidatosFueraDeOrden}: completaron pero no llegaron al mínimo.</li>
 *   <li>El resto: cuestionarios que no se completaron, agrupados por estado.</li>
 * </ul>
 */
public record ReporteOrdenMeritoDTO(Long idPuesto, String codigoPuesto, String nombreEmpresa, String nombrePuesto,
                                    String emitidoPor, LocalDateTime fechaEmision,
                                    List<CandidatoResultadoDTO> candidatosDentroDeOrden,
                                    List<CandidatoResultadoDTO> candidatosFueraDeOrden,
                                    List<CandidatoResultadoDTO> candidatosActivos,
                                    List<CandidatoResultadoDTO> candidatosEnProceso,
                                    List<CandidatoResultadoDTO> candidatosIncompletos,
                                    List<CandidatoResultadoDTO> candidatosSinContestar) {
}
