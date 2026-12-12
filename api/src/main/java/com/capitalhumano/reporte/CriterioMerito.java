package com.capitalhumano.reporte;

import com.capitalhumano.reporte.dao.CuestionarioResultado;

import java.util.Map;

/**
 * Patrón Strategy: define cuándo un cuestionario completado entra en el orden de mérito.
 * Si cambia la regla (por ejemplo, ponderar competencias) se agrega otra implementación
 * sin tocar {@link ServicioReporte}.
 */
@FunctionalInterface
public interface CriterioMerito {

    /**
     * @param cuestionario cuestionario completado
     * @param minimos      puntaje mínimo exigido por competencia (clave: id de la competencia)
     */
    boolean cumple(CuestionarioResultado cuestionario, Map<Long, Integer> minimos);
}
