package com.capitalhumano.catalogo.dao;

import com.capitalhumano.catalogo.Opcion;
import java.util.List;

public interface OpcionDao {
    boolean existePreguntaActiva(Long idPregunta);
    boolean existeOrdenVisualizacion(Long idPregunta, Integer ordenVisualizacion);
    List<Opcion> buscarPorPregunta(Long idPregunta);
    Opcion guardar(Opcion opcion);
}
