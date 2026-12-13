package com.capitalhumano.catalogo.dao;

import com.capitalhumano.catalogo.Opcion;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OpcionDao {
    boolean existePreguntaActiva(Long idPregunta);
    boolean existeOrdenVisualizacion(Long idPregunta, Integer ordenVisualizacion);
    List<Opcion> buscarPorPregunta(Long idPregunta);
    Page<Opcion> buscarPorTexto(String texto, Pageable pageable);
    Opcion guardar(Opcion opcion);
    Opcion buscarPorId(Long id);
    void eliminar(Long id);
}
