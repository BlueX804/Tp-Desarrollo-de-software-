package com.capitalhumano.puesto;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de Puesto (PuestoDAOImpl del diagrama lo genera Spring Data). */
public interface PuestoDAO extends JpaRepository<Puesto, Long> {

    /** Código único entre los puestos activos (índice parcial uq_puesto_codigo en db/schema.sql). */
    boolean existsByCodigoIgnoreCaseAndFechaBajaIsNull(String codigo);

    /** Nombre único entre los puestos activos (índice parcial uq_puesto_nombre en db/schema.sql). */
    boolean existsByNombreIgnoreCaseAndFechaBajaIsNull(String nombre);
}
