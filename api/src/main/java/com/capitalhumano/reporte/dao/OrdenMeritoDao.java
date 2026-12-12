package com.capitalhumano.reporte.dao;

import com.capitalhumano.reporte.dto.PaginaDTO;
import com.capitalhumano.reporte.FiltroPuestoOrdenMerito;
import com.capitalhumano.reporte.dto.EvaluacionOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.FiltrosOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.PuestoOrdenMeritoDTO;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Consultas de solo lectura del CU 28. Usa SQL nativo contra el esquema compartido
 * ({@code db/schema.sql}) para no depender de las entidades de otros módulos.
 */
public interface OrdenMeritoDao {

    /** Empresas y puestos vigentes (sin baja) para los dropdowns. */
    FiltrosOrdenMeritoDTO obtenerOpcionesDeFiltro();

    /** Puestos vigentes que cumplen el filtro, con sus conteos. {@code pagina} es base 0. */
    PaginaDTO<PuestoOrdenMeritoDTO> buscarPuestos(FiltroPuestoOrdenMerito filtro, int pagina, int tamanio);

    Optional<PuestoInfo> buscarPuesto(Long idPuesto);

    /** Evaluaciones del puesto (más antigua primero) con sus conteos de candidatos y completadas. */
    List<EvaluacionOrdenMeritoDTO> buscarEvaluaciones(Long idPuesto);

    /** Puntaje mínimo exigido por competencia para el puesto (clave: id de la competencia). */
    Map<Long, Integer> buscarMinimosRequeridos(Long idPuesto);

    /**
     * Cuestionarios del puesto, con sus puntajes por competencia.
     *
     * @param idEvaluacion si no es null, solo los de esa evaluación
     */
    List<CuestionarioResultado> buscarCuestionarios(Long idPuesto, Long idEvaluacion);
}
