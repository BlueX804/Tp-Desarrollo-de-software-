package com.capitalhumano.catalogo.dao;

import com.capitalhumano.catalogo.Opcion;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class OpcionDaoJpa implements OpcionDao {
    private final OpcionJpaRepository repository;

    OpcionDaoJpa(OpcionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePreguntaActiva(Long idPregunta) {
        return repository.existePreguntaActiva(idPregunta);
    }

    @Override
    public boolean existeOrdenVisualizacion(Long idPregunta, Integer ordenVisualizacion) {
        return repository.existsByIdPreguntaAndOrdenVisualizacion(idPregunta, ordenVisualizacion);
    }

    @Override
    public List<Opcion> buscarPorPregunta(Long idPregunta) {
        return repository.findByIdPreguntaOrderByOrdenVisualizacionAsc(idPregunta);
    }

    @Override
    public Page<Opcion> buscarPorTexto(String texto, Pageable pageable) {
        return repository.findByTextoContainingIgnoreCase(texto == null ? "" : texto.trim(), pageable);
    }

    @Override
    public Opcion guardar(Opcion opcion) {
        return repository.saveAndFlush(opcion);
    }

    @Override
    public Opcion buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
