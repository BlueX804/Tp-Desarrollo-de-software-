package com.capitalhumano.candidato.dao;

import com.capitalhumano.common.TipoDocumento;
import com.capitalhumano.evaluacion.Candidato;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.jspecify.annotations.NonNull;

/** Contrato de acceso a candidatos; el servicio no depende de JPA. */
public interface CandidatoDao {
    boolean existePorNroCandidato(Long nroCandidato);
    boolean existePorDocumento(TipoDocumento tipoDocumento, String nroDocumento);
    Candidato guardar(Candidato candidato);
    java.util.Optional<Candidato> buscarPorId(Long id);
    List<Candidato> buscarPorNrosCandidato(Collection<Long> numeros);
    Page<@org.jspecify.annotations.NonNull Candidato> buscarFiltrado(String nombre, String apellido, Long nroCandidato,
                                            @NonNull Pageable pageable);
}
