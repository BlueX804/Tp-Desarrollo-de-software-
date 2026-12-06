package com.capitalhumano.catalogo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de Factor (FactorDAOImpl del diagrama lo genera Spring Data). */
public interface FactorDAO extends JpaRepository<Factor, Long> {

    /** El código es único en toda la tabla (también entre los dados de baja): ver db/schema.sql. */
    boolean existsByCodigoIgnoreCase(String codigo);

    /** El nombre no puede repetirse entre los factores activos de una misma competencia. */
    boolean existsByCompetenciaIdAndNombreIgnoreCaseAndFechaBajaIsNull(Long idCompetencia, String nombre);

    /** La base tiene UNIQUE (id_competencia, nro_orden) sin distinguir activos de dados de baja. */
    boolean existsByCompetenciaIdAndNroOrden(Long idCompetencia, Integer nroOrden);

    /** Todos los factores de una competencia (activos y dados de baja), en orden: para calcular números libres. */
    List<Factor> findByCompetenciaIdOrderByNroOrdenAsc(Long idCompetencia);

    /** buscarPorCompetencia del diagrama: los activos de una competencia, en orden. */
    List<Factor> findByCompetenciaIdAndFechaBajaIsNullOrderByNroOrdenAsc(Long idCompetencia);

    /** Todos los factores activos, ordenados por nombre (CU 16). */
    List<Factor> findByFechaBajaIsNullOrderByNombreAsc();
}
