package com.capitalhumano.evaluacion;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.capitalhumano.common.TipoDocumento;

@Repository("evaluacionCandidatoDaoJpa")
public class CandidatoDaoJpa implements CandidatoDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Candidato> buscarPorId(Long id) {
        return Optional.ofNullable(em.find(Candidato.class, id));
    }

    @Override
    public List<Candidato> buscarPorIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return em.createQuery("SELECT c FROM Candidato c WHERE c.id IN :ids", Candidato.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    @Override
    public Optional<Candidato> buscarPorDocumento(TipoDocumento tipoDocumento, String nroDocumento) {
        List<Candidato> resultados = em.createQuery(
                "SELECT c FROM Candidato c WHERE c.tipoDocumento = :tipo AND c.nroDocumento = :nro",
                Candidato.class)
                .setParameter("tipo", tipoDocumento)
                .setParameter("nro", nroDocumento)
                .getResultList();
        return resultados.stream().findFirst();
    }

    @Override
    public List<Candidato> buscarFiltrados(String nombre, String apellido, Long nroCandidato, int pagina, int tamanio) {
        StringBuilder jpql = new StringBuilder("SELECT c FROM Candidato c WHERE 1=1");
        Map<String, Object> params = agregarFiltros(jpql, nombre, apellido, nroCandidato);
        jpql.append(" ORDER BY c.apellido ASC, c.nombre ASC");

        TypedQuery<Candidato> query = em.createQuery(jpql.toString(), Candidato.class);
        params.forEach(query::setParameter);
        query.setFirstResult(pagina * tamanio);
        query.setMaxResults(tamanio);
        return query.getResultList();
    }

    @Override
    public long contarFiltrados(String nombre, String apellido, Long nroCandidato) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(c) FROM Candidato c WHERE 1=1");
        Map<String, Object> params = agregarFiltros(jpql, nombre, apellido, nroCandidato);

        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
        params.forEach(query::setParameter);
        return query.getSingleResult();
    }

    private Map<String, Object> agregarFiltros(StringBuilder jpql, String nombre, String apellido, Long nroCandidato) {
        Map<String, Object> params = new HashMap<>();
        if (nombre != null && !nombre.isBlank()) {
            jpql.append(" AND LOWER(c.nombre) LIKE LOWER(:nombre)");
            params.put("nombre", "%" + nombre.trim() + "%");
        }
        if (apellido != null && !apellido.isBlank()) {
            jpql.append(" AND LOWER(c.apellido) LIKE LOWER(:apellido)");
            params.put("apellido", "%" + apellido.trim() + "%");
        }
        if (nroCandidato != null) {
            jpql.append(" AND CAST(c.nroCandidato AS string) LIKE :nroCandidato");
            params.put("nroCandidato", "%" + nroCandidato + "%");
        }
        return params;
    }
}
