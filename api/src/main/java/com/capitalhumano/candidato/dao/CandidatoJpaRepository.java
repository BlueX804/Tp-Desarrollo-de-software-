package com.capitalhumano.candidato.dao;


import com.capitalhumano.common.TipoDocumento;
import com.capitalhumano.evaluacion.Candidato;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface CandidatoJpaRepository extends JpaRepository<Candidato, Long>, JpaSpecificationExecutor<Candidato> {
    boolean existsByNroCandidato(Long nroCandidato);
    boolean existsByTipoDocumentoAndNroDocumento(TipoDocumento tipoDocumento, String nroDocumento);
    List<Candidato> findByNroCandidatoIn(Collection<Long> numeros);
}
