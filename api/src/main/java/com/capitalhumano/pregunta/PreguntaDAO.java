package com.capitalhumano.pregunta;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a datos de Pregunta (PreguntaDAOImpl del diagrama lo genera Spring Data). */
public interface PreguntaDAO extends JpaRepository<Pregunta, Long> {

    /** Lo usa el CU 24/29 para validar que la pregunta exista y no esté dada de baja. */
    boolean existsByIdAndFechaBajaIsNull(Long id);

    /** Todas las preguntas activas por nombre (combo de la pantalla de opciones del CU 24/29). */
    List<Pregunta> findByFechaBajaIsNullOrderByNombreAsc();

    /**
     * buscarFiltrado del diagrama (CU 20). Los criterios nulos no filtran y el nombre se busca
     * con "contiene" (requerimiento especial del CU). Trae factor y competencia para armar la grilla.
     */
    @Query("""
            select p from Pregunta p
              join fetch p.factor f
              join fetch f.competencia c
            where p.fechaBaja is null
              and (:idCompetencia is null or c.id = :idCompetencia)
              and (:idFactor is null or f.id = :idFactor)
              and upper(p.nombre) like concat('%', upper(:nombre), '%')
            order by c.nombre, f.nroOrden, p.nombre
            """)
    List<Pregunta> buscarFiltrado(@Param("idCompetencia") Long idCompetencia,
                                  @Param("idFactor") Long idFactor,
                                  @Param("nombre") String nombre);

    /** buscarActivaPorId del diagrama: la pregunta con su factor y su competencia. */
    @Query("""
            select p from Pregunta p
              join fetch p.factor f
              join fetch f.competencia
            where p.id = :id and p.fechaBaja is null
            """)
    Optional<Pregunta> buscarActivaPorId(@Param("id") Long id);

    /** existePorNombreYFactor del diagrama: el nombre no se repite entre las activas de un factor (alta). */
    boolean existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNull(Long idFactor, String nombre);

    /** Igual que el anterior, pero sin contar a la pregunta que se está modificando (CU 22). */
    boolean existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNullAndIdNot(Long idFactor, String nombre, Long id);

    /** existePorTextoYFactor del diagrama: el texto no se repite entre las activas de un factor (alta). */
    boolean existsByFactorIdAndTextoIgnoreCaseAndFechaBajaIsNull(Long idFactor, String texto);

    /** Igual que el anterior, pero sin contar a la pregunta que se está modificando (CU 22). */
    boolean existsByFactorIdAndTextoIgnoreCaseAndFechaBajaIsNullAndIdNot(Long idFactor, String texto, Long id);

    /**
     * Una opción que ya aparece en algún cuestionario (item_opcion) no se puede borrar:
     * la base la referencia por FK y se perdería la respuesta del candidato.
     */
    @Query("select count(io) > 0 from ItemOpcion io where io.opcion.id = :idOpcion")
    boolean opcionUsadaEnCuestionarios(@Param("idOpcion") Long idOpcion);
}
