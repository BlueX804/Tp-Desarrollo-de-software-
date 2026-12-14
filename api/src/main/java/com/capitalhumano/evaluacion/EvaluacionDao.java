package com.capitalhumano.evaluacion;

import java.util.List;
import java.util.Optional;
import com.capitalhumano.pregunta.Pregunta;
import com.capitalhumano.puesto.Puesto;

public interface EvaluacionDao {

    Evaluacion guardar(Evaluacion evaluacion);

    Optional<Evaluacion> buscarPorId(Long id);

    boolean existeCodigo(String codigo);

    List<Puesto> listarPuestosActivos();

    Optional<Puesto> buscarPuestoConCompetencias(Long idPuesto);

    List<Pregunta> listarPreguntasActivasPorFactor(Long idFactor);
}
