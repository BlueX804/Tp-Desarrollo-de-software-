package com.capitalhumano.evaluacion;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.capitalhumano.pregunta.Pregunta;
import com.capitalhumano.puesto.Puesto;

@Repository
public class EvaluacionDaoJpa implements EvaluacionDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Evaluacion guardar(Evaluacion evaluacion) {
        if (evaluacion.getId() == null) {
            em.persist(evaluacion);
            return evaluacion;
        }
        return em.merge(evaluacion);
    }

    @Override
    public Optional<Evaluacion> buscarPorId(Long id) {
        List<Evaluacion> res = em.createQuery(
                "SELECT DISTINCT e FROM Evaluacion e "
                + "JOIN FETCH e.puesto p "
                + "JOIN FETCH p.empresa "
                + "LEFT JOIN FETCH e.cuestionarios c "
                + "LEFT JOIN FETCH c.candidato "
                + "WHERE e.id = :id",
                Evaluacion.class)
                .setParameter("id", id)
                .getResultList();
        return res.stream().findFirst();
    }

    @Override
    public boolean existeCodigo(String codigo) {
        Long count = em.createQuery("SELECT COUNT(e) FROM Evaluacion e WHERE e.codigo = :codigo", Long.class)
                .setParameter("codigo", codigo)
                .getSingleResult();
        return count > 0;
    }

    @Override
    public List<Puesto> listarPuestosActivos() {
        return em.createQuery(
                "SELECT DISTINCT p FROM Puesto p "
                + "JOIN FETCH p.empresa "
                + "LEFT JOIN FETCH p.competencias cp "
                + "LEFT JOIN FETCH cp.competencia "
                + "WHERE p.fechaBaja IS NULL "
                + "ORDER BY p.nombre ASC",
                Puesto.class)
                .getResultList();
    }

    @Override
    public Optional<Puesto> buscarPuestoConCompetencias(Long idPuesto) {
        List<Puesto> res = em.createQuery(
                "SELECT DISTINCT p FROM Puesto p "
                + "JOIN FETCH p.empresa "
                + "LEFT JOIN FETCH p.competencias cp "
                + "LEFT JOIN FETCH cp.competencia c "
                + "WHERE p.id = :idPuesto AND p.fechaBaja IS NULL",
                Puesto.class)
                .setParameter("idPuesto", idPuesto)
                .getResultList();
        return res.stream().findFirst();
    }

    @Override
    public List<Pregunta> listarPreguntasActivasPorFactor(Long idFactor) {
        return em.createQuery(
                "SELECT DISTINCT pr FROM Pregunta pr "
                + "LEFT JOIN FETCH pr.opciones "
                + "WHERE pr.factor.id = :idFactor AND pr.fechaBaja IS NULL",
                Pregunta.class)
                .setParameter("idFactor", idFactor)
                .getResultList();
    }
}