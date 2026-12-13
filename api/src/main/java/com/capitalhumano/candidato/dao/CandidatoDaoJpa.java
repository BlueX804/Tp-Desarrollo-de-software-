package com.capitalhumano.candidato.dao;

import com.capitalhumano.common.TipoDocumento;
import com.capitalhumano.evaluacion.Candidato;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Repository
public class CandidatoDaoJpa implements CandidatoDao {

    private final CandidatoJpaRepository repository;

    CandidatoDaoJpa(CandidatoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePorNroCandidato(Long nroCandidato) {
        return repository.existsByNroCandidato(nroCandidato);
    }

    @Override
    public boolean existePorDocumento(TipoDocumento tipoDocumento, String nroDocumento) {
        return repository.existsByTipoDocumentoAndNroDocumento(tipoDocumento, nroDocumento);
    }

    @Override
    public Candidato guardar(Candidato candidato) {
        return repository.save(Objects.requireNonNull(candidato, "candidato no puede ser null"));
    }

    @Override
    public java.util.Optional<Candidato> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Candidato> buscarPorNrosCandidato(Collection<Long> numeros) {
        return repository.findByNroCandidatoIn(numeros);
    }

    @Override
    public Page<@NonNull Candidato> buscarFiltrado(String nombre, String apellido, Long nroCandidato,
                                                   @NonNull Pageable pageable) {
        Specification<Candidato> filtro = (root, query, cb) -> cb.conjunction();
        if (nombre != null && !nombre.isBlank()) {
            String valor = "%" + nombre.toLowerCase(Locale.ROOT).trim() + "%";
            filtro = filtro.and((root, query, cb) -> cb.like(cb.lower(root.get("nombre")), valor));
        }
        if (apellido != null && !apellido.isBlank()) {
            String valor = "%" + apellido.toLowerCase(Locale.ROOT).trim() + "%";
            filtro = filtro.and((root, query, cb) -> cb.like(cb.lower(root.get("apellido")), valor));
        }
        if (nroCandidato != null) {
            filtro = filtro.and((root, query, cb) -> cb.equal(root.get("nroCandidato"), nroCandidato));
        }
        return repository.findAll(filtro, pageable);
    }
}
