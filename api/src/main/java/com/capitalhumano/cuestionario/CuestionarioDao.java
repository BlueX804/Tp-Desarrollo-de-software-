package com.capitalhumano.cuestionario;

import java.util.List;
import java.util.Optional;
import com.capitalhumano.common.TipoDocumento;

public interface CuestionarioDao {

    Cuestionario guardar(Cuestionario cuestionario);

    Optional<Cuestionario> buscarPorId(Long id);

    Optional<Cuestionario> buscarPorCredenciales(TipoDocumento tipoDocumento, String nroDocumento, String claveIngreso);

    boolean existeClaveIngreso(String claveIngreso);

    List<Cuestionario> buscarActivosOEnProcesoPorCandidatos(List<Long> idsCandidatos);
}
