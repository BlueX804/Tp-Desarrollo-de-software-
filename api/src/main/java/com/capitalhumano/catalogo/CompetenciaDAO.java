package com.capitalhumano.catalogo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de Competencia. Spring Data genera la implementación a partir
 * del nombre de cada método (CompetenciaDAOImpl del diagrama).
 */
public interface CompetenciaDAO extends JpaRepository<Competencia, Long> {

    /** El código es único en toda la tabla (también entre las dadas de baja): ver db/schema.sql. */
    boolean existsByCodigoIgnoreCase(String codigo);

    /** El nombre no puede repetirse entre las competencias activas. */
    boolean existsByNombreIgnoreCaseAndFechaBajaIsNull(String nombre);

    /** Búsqueda "contiene" por nombre entre las activas (CU 12), ordenada alfabéticamente. */
    List<Competencia> findByNombreContainingIgnoreCaseAndFechaBajaIsNullOrderByNombreAsc(String nombre);
}
