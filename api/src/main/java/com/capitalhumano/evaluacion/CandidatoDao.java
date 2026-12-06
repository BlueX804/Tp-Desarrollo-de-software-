package com.capitalhumano.evaluacion;

import java.util.List;
import java.util.Optional;
import com.capitalhumano.common.TipoDocumento;

public interface CandidatoDao {

    Optional<Candidato> buscarPorId(Long id);

    List<Candidato> buscarPorIds(List<Long> ids);

    Optional<Candidato> buscarPorDocumento(TipoDocumento tipoDocumento, String nroDocumento);

    List<Candidato> buscarFiltrados(String nombre, String apellido, Long nroCandidato, int pagina, int tamanio);

    long contarFiltrados(String nombre, String apellido, Long nroCandidato);
}