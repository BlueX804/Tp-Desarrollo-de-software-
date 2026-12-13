package com.capitalhumano.reporte.dao;

import com.capitalhumano.reporte.FiltroPuestoOrdenMerito;
import com.capitalhumano.reporte.dto.EmpresaFiltroDTO;
import com.capitalhumano.reporte.dto.EvaluacionOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.FiltrosOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.PaginaDTO;
import com.capitalhumano.reporte.dto.PuestoFiltroDTO;
import com.capitalhumano.reporte.dto.PuestoOrdenMeritoDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación de {@link OrdenMeritoDao} con consultas nativas sobre el esquema de {@code db/schema.sql}.
 * Son consultas de lectura para un reporte (agrupan y cuentan), por eso se escriben en SQL en lugar de
 * recorrer las entidades JPA. Todos los valores van como parámetros nombrados (nunca concatenados).
 */
@Repository
public class OrdenMeritoDaoJpa implements OrdenMeritoDao {

    private static final String ESTADO_COMPLETADO = "COMPLETADO";

    @PersistenceContext
    private EntityManager em;

    @Override
    @SuppressWarnings("unchecked")
    public FiltrosOrdenMeritoDTO obtenerOpcionesDeFiltro() {
        List<Object[]> filasEmpresas = em.createNativeQuery(
                "SELECT id, nombre FROM empresa WHERE fecha_baja IS NULL ORDER BY nombre").getResultList();
        List<Object[]> filasPuestos = em.createNativeQuery(
                "SELECT id, codigo, nombre, id_empresa FROM puesto WHERE fecha_baja IS NULL ORDER BY nombre, codigo")
                .getResultList();
        return new FiltrosOrdenMeritoDTO(
                filasEmpresas.stream().map(f -> new EmpresaFiltroDTO(largo(f[0]), (String) f[1])).toList(),
                filasPuestos.stream().map(f -> new PuestoFiltroDTO(largo(f[0]), (String) f[1], (String) f[2],
                        largo(f[3]))).toList());
    }

    @Override
    @SuppressWarnings("unchecked")
    public PaginaDTO<PuestoOrdenMeritoDTO> buscarPuestos(FiltroPuestoOrdenMerito filtro, int pagina, int tamanio) {
        Map<String, Object> params = new HashMap<>();
        StringBuilder donde = new StringBuilder(" WHERE p.fecha_baja IS NULL");
        if (filtro.idEmpresa() != null) {
            donde.append(" AND p.id_empresa = :idEmpresa");
            params.put("idEmpresa", filtro.idEmpresa());
        }
        if (filtro.idPuesto() != null) {
            donde.append(" AND p.id = :idPuesto");
            params.put("idPuesto", filtro.idPuesto());
        }
        if (filtro.codigo() != null) {
            donde.append(" AND LOWER(p.codigo) LIKE :codigo ESCAPE '\\'");
            params.put("codigo", "%" + escaparLike(filtro.codigo().toLowerCase()) + "%");
        }

        Query conteo = em.createNativeQuery("SELECT COUNT(*) FROM puesto p" + donde);
        params.forEach(conteo::setParameter);
        long total = largo(conteo.getSingleResult());

        Query consulta = em.createNativeQuery(
                "SELECT p.id, p.codigo, p.nombre, p.id_empresa, e.nombre AS empresa,"
                        + " COUNT(c.id) AS candidatos,"
                        + " COUNT(c.id) FILTER (WHERE c.estado = '" + ESTADO_COMPLETADO + "') AS completadas"
                        + " FROM puesto p"
                        + " JOIN empresa e ON e.id = p.id_empresa"
                        + " LEFT JOIN evaluacion ev ON ev.id_puesto = p.id"
                        + " LEFT JOIN cuestionario c ON c.id_evaluacion = ev.id"
                        + donde
                        + " GROUP BY p.id, e.id"
                        + " ORDER BY p.codigo, p.id");
        params.forEach(consulta::setParameter);
        consulta.setFirstResult(pagina * tamanio);
        consulta.setMaxResults(tamanio);
        List<Object[]> filas = consulta.getResultList();

        return PaginaDTO.de(filas.stream().map(f -> new PuestoOrdenMeritoDTO(
                largo(f[0]), (String) f[1], (String) f[2], largo(f[3]), (String) f[4],
                largo(f[5]), largo(f[6]))).toList(), pagina, tamanio, total);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Optional<PuestoInfo> buscarPuesto(Long idPuesto) {
        List<Object[]> filas = em.createNativeQuery(
                "SELECT p.id, p.codigo, p.nombre, e.nombre AS empresa"
                        + " FROM puesto p JOIN empresa e ON e.id = p.id_empresa"
                        + " WHERE p.id = :id AND p.fecha_baja IS NULL")
                .setParameter("id", idPuesto)
                .getResultList();
        return filas.stream()
                .map(f -> new PuestoInfo(largo(f[0]), (String) f[1], (String) f[2], (String) f[3]))
                .findFirst();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<EvaluacionOrdenMeritoDTO> buscarEvaluaciones(Long idPuesto) {
        List<Object[]> filas = em.createNativeQuery(
                "SELECT ev.id, ev.codigo, ev.fecha_creacion,"
                        + " COUNT(c.id) AS candidatos,"
                        + " COUNT(c.id) FILTER (WHERE c.estado = '" + ESTADO_COMPLETADO + "') AS completadas"
                        + " FROM evaluacion ev LEFT JOIN cuestionario c ON c.id_evaluacion = ev.id"
                        + " WHERE ev.id_puesto = :idPuesto"
                        + " GROUP BY ev.id"
                        + " ORDER BY ev.fecha_creacion, ev.id")
                .setParameter("idPuesto", idPuesto)
                .getResultList();
        return filas.stream().map(f -> new EvaluacionOrdenMeritoDTO(largo(f[0]), (String) f[1], fecha(f[2]),
                largo(f[3]), largo(f[4]))).toList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<Long, Integer> buscarMinimosRequeridos(Long idPuesto) {
        List<Object[]> filas = em.createNativeQuery(
                "SELECT id_competencia, ponderacion_requerida FROM competencia_puesto WHERE id_puesto = :idPuesto")
                .setParameter("idPuesto", idPuesto)
                .getResultList();
        Map<Long, Integer> minimos = new HashMap<>();
        filas.forEach(f -> minimos.put(largo(f[0]), ((Number) f[1]).intValue()));
        return minimos;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<CuestionarioResultado> buscarCuestionarios(Long idPuesto, Long idEvaluacion) {
        String filtroEvaluacion = idEvaluacion == null ? "" : " AND ev.id = :idEvaluacion";

        // puntajes por competencia, agrupados por cuestionario
        Query consultaPuntajes = em.createNativeQuery(
                "SELECT pc.id_cuestionario, pc.id_competencia, pc.puntaje"
                        + " FROM puntaje_competencia pc"
                        + " JOIN cuestionario c ON c.id = pc.id_cuestionario"
                        + " JOIN evaluacion ev ON ev.id = c.id_evaluacion"
                        + " WHERE ev.id_puesto = :idPuesto" + filtroEvaluacion);
        Query consultaCuestionarios = em.createNativeQuery(
                "SELECT c.id, c.estado, c.puntaje_total, c.fecha_hora_inicio, c.fecha_hora_fin, c.cantidad_accesos,"
                        + " ca.nombre, ca.apellido, ca.tipo_documento, ca.nro_documento, ca.nro_candidato"
                        + " FROM cuestionario c"
                        + " JOIN evaluacion ev ON ev.id = c.id_evaluacion"
                        + " JOIN candidato ca ON ca.id = c.id_candidato"
                        + " WHERE ev.id_puesto = :idPuesto" + filtroEvaluacion);
        for (Query q : List.of(consultaPuntajes, consultaCuestionarios)) {
            q.setParameter("idPuesto", idPuesto);
            if (idEvaluacion != null) {
                q.setParameter("idEvaluacion", idEvaluacion);
            }
        }

        Map<Long, Map<Long, Double>> puntajes = new HashMap<>();
        List<Object[]> filasPuntajes = consultaPuntajes.getResultList();
        for (Object[] f : filasPuntajes) {
            puntajes.computeIfAbsent(largo(f[0]), k -> new HashMap<>())
                    .put(largo(f[1]), ((Number) f[2]).doubleValue());
        }

        List<Object[]> filas = consultaCuestionarios.getResultList();
        return filas.stream().map(f -> new CuestionarioResultado(
                largo(f[0]), (String) f[1],
                f[2] == null ? null : ((Number) f[2]).doubleValue(),
                fechaHora(f[3]), fechaHora(f[4]),
                ((Number) f[5]).intValue(),
                (String) f[6], (String) f[7], (String) f[8], (String) f[9],
                largo(f[10]),
                puntajes.getOrDefault(largo(f[0]), Map.of()))).toList();
    }

    /** Escapa los comodines de LIKE para que el texto buscado se tome literal. */
    static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    // ---------- conversiones: según el driver, las columnas nativas llegan con distintos tipos ----------

    private static long largo(Object valor) {
        return ((Number) valor).longValue();
    }

    private static LocalDate fecha(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof LocalDate fecha) {
            return fecha;
        }
        if (valor instanceof java.sql.Date fecha) {
            return fecha.toLocalDate();
        }
        if (valor instanceof LocalDateTime fechaHora) {
            return fechaHora.toLocalDate();
        }
        throw new IllegalStateException("Tipo de fecha no soportado: " + valor.getClass());
    }

    private static LocalDateTime fechaHora(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof LocalDateTime fechaHora) {
            return fechaHora;
        }
        if (valor instanceof Timestamp marca) {
            return marca.toLocalDateTime();
        }
        if (valor instanceof Instant instante) {
            return LocalDateTime.ofInstant(instante, ZoneId.systemDefault());
        }
        throw new IllegalStateException("Tipo de fecha y hora no soportado: " + valor.getClass());
    }
}
