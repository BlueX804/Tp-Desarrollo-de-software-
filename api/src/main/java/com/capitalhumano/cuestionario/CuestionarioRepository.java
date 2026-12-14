package com.capitalhumano.cuestionario;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuestionarioRepository extends JpaRepository<Cuestionario, Long> {
    Optional<Cuestionario> findByClaveIngreso(String claveIngreso);
}
