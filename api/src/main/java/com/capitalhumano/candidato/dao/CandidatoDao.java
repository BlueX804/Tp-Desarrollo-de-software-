package com.capitalhumano.candidato.dao;

import com.capitalhumano.common.TipoDocumento;
import com.capitalhumano.evaluacion.Candidato;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Contrato de acceso a candidatos; el servicio no depende de JPA. */
public interface CandidatoDao {
    boolean existePorNroCandidato(Long nroCandidato);
    boolean existePorDocumento(TipoDocumento tipoDocumento, String nroDocumento);
    Candidato guardar(Candidato candidato);
    List<Candidato> buscarPorNrosCandidato(Collection<Long> numeros);
    Page<@NonNull Candidato> buscarFiltrado(String nombre, String apellido, Long nroCandidato,
                                            @NonNull Pageable pageable);
}
