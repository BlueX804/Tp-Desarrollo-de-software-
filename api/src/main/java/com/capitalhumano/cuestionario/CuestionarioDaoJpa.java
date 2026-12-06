package com.capitalhumano.cuestionario;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.capitalhumano.common.TipoDocumento;

@Repository
public class CuestionarioDaoJpa implements CuestionarioDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Cuestionario guardar(Cuestionario cuestionario) {
        if (cuestionario.getId() == null) {
            em.persist(cuestionario);
            return cuestionario;
        }
        return em.merge(cuestionario);
    }

    @Override
    public Optional<Cuestionario> buscarPorId(Long id) {
        List<Cuestionario> res = em.createQuery(
                "SELECT DISTINCT c FROM Cuestionario c "
                + "JOIN FETCH c.candidato "
                + "JOIN FETCH c.evaluacion e "
                + "JOIN FETCH e.puesto p "
                + "JOIN FETCH p.empresa "
                + "WHERE c.id = :id",
                Cuestionario.class)
                .setParameter("id", id)
                .getResultList();
        return res.stream().findFirst();
    }

    @Override
    public Optional<Cuestionario> buscarPorCredenciales(TipoDocumento tipoDocumento, String nroDocumento, String claveIngreso) {
        List<Cuestionario> res = em.createQuery(
                "SELECT DISTINCT c FROM Cuestionario c "
                + "JOIN FETCH c.candidato cand "
                + "JOIN FETCH c.evaluacion e "
                + "JOIN FETCH e.puesto p "
                + "JOIN FETCH p.empresa "
                + "WHERE cand.tipoDocumento = :tipo "
                + "AND cand.nroDocumento = :nro "
                + "AND c.claveIngreso = :clave",
                Cuestionario.class)
                .setParameter("tipo", tipoDocumento)
                .setParameter("nro", nroDocumento)
                .setParameter("clave", claveIngreso)
                .getResultList();
        return res.stream().findFirst();
    }

    @Override
    public boolean existeClaveIngreso(String claveIngreso) {
        Long count = em.createQuery(
                "SELECT COUNT(c) FROM Cuestionario c WHERE c.claveIngreso = :clave", Long.class)
                .setParameter("clave", claveIngreso)
                .getSingleResult();
        return count > 0;
    }

    @Override
    public List<Cuestionario> buscarActivosOEnProcesoPorCandidatos(List<Long> idsCandidatos) {
        if (idsCandidatos == null || idsCandidatos.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                "SELECT DISTINCT c FROM Cuestionario c "
                + "JOIN FETCH c.candidato cand "
                + "WHERE cand.id IN :ids AND c.estado IN :estados",
                Cuestionario.class)
                .setParameter("ids", idsCandidatos)
                .setParameter("estados", List.of(EstadoCuestionario.ACTIVO, EstadoCuestionario.EN_PROCESO))
                .getResultList();
    }
}
