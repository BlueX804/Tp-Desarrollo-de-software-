package com.capitalhumano.puesto;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de Empresa (EmpresaDAOImpl del diagrama lo genera Spring Data). */
public interface EmpresaDAO extends JpaRepository<Empresa, Long> {

    /** Empresas activas para el combo de la pantalla de puestos. */
    List<Empresa> findByFechaBajaIsNullOrderByNombreAsc();
}
