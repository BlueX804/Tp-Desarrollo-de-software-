package com.capitalhumano.pregunta;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {
    boolean existsByIdAndFechaBajaIsNull(Long id);
    List<Pregunta> findByFechaBajaIsNullOrderByNombreAsc();
}
