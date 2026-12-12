package com.capitalhumano.catalogo.dao;

import com.capitalhumano.catalogo.Opcion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

interface OpcionJpaRepository extends JpaRepository<Opcion, Long> {

    List<Opcion> findByIdPreguntaOrderByOrdenVisualizacionAsc(Long idPregunta);

    boolean existsByIdPreguntaAndOrdenVisualizacion(Long idPregunta, Integer ordenVisualizacion);

    Page<Opcion> findByTextoContainingIgnoreCase(String texto, Pageable pageable);

    @Query(value = "select exists (select 1 from pregunta where id = :idPregunta and fecha_baja is null)",
            nativeQuery = true)
    boolean existePreguntaActiva(@Param("idPregunta") Long idPregunta);
}
