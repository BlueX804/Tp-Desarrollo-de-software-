package com.capitalhumano.reporte;

import com.capitalhumano.reporte.dao.CuestionarioResultado;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * Criterio por defecto: el candidato debe alcanzar (>=) el mínimo requerido en TODAS las competencias
 * del puesto. Una competencia sin puntaje cuenta como no alcanzada. Si el puesto no exige
 * ninguna competencia, todos los que completaron entran.
 */
@Component
public class CumpleMinimosPorCompetencia implements CriterioMerito {

    @Override
    public boolean cumple(CuestionarioResultado cuestionario, Map<Long, Integer> minimos) {
        return minimos.entrySet().stream().allMatch(minimo ->
                Optional.ofNullable(cuestionario.puntajesPorCompetencia().get(minimo.getKey()))
                        .map(obtenido -> obtenido >= minimo.getValue())
                        .orElse(false));
    }
}
