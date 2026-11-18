package com.capitalhumano.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultorDAO extends JpaRepository<Consultor, Long> {

    Optional<Consultor> findByNombreUsuario(String nombreUsuario);
}
