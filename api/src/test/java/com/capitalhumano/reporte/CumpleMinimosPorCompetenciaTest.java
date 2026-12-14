package com.capitalhumano.reporte;

import com.capitalhumano.reporte.dao.CuestionarioResultado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Criterio de mérito: mínimos por competencia")
class CumpleMinimosPorCompetenciaTest {

    private final CriterioMerito criterio = new CumpleMinimosPorCompetencia();
    private final Map<Long, Integer> minimos = Map.of(1L, 5, 2L, 6);

    private static CuestionarioResultado conPuntajes(Map<Long, Double> puntajes) {
        return new CuestionarioResultado(1L, "COMPLETADO", 7.0, null, null, 1, "N", "A", "DNI", "1", 1L, puntajes);
    }

    @Test
    @DisplayName("Supera el mínimo en todas las competencias")
    void superaTodos() {
        assertTrue(criterio.cumple(conPuntajes(Map.of(1L, 9.0, 2L, 8.0)), minimos));
    }

    @Test
    @DisplayName("Igualar el mínimo alcanza")
    void igualaElMinimo() {
        assertTrue(criterio.cumple(conPuntajes(Map.of(1L, 5.0, 2L, 6.0)), minimos));
    }

    @Test
    @DisplayName("Quedar debajo en una sola competencia no alcanza")
    void debajoEnUna() {
        assertFalse(criterio.cumple(conPuntajes(Map.of(1L, 4.9, 2L, 9.0)), minimos));
    }

    @Test
    @DisplayName("Una competencia sin puntaje cuenta como no alcanzada")
    void faltaCompetencia() {
        assertFalse(criterio.cumple(conPuntajes(Map.of(1L, 9.0)), minimos));
    }

    @Test
    @DisplayName("Un puesto sin competencias exigidas no filtra a nadie")
    void sinMinimos() {
        assertTrue(criterio.cumple(conPuntajes(Map.of()), Map.of()));
    }
}
