package com.capitalhumano.evaluacion;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import com.capitalhumano.catalogo.Competencia;
import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.common.NegocioException;
import com.capitalhumano.cuestionario.Cuestionario;
import com.capitalhumano.cuestionario.CuestionarioDao;
import com.capitalhumano.cuestionario.EstadoCuestionario;
import com.capitalhumano.pregunta.Pregunta;
import com.capitalhumano.puesto.CompetenciaPuesto;
import com.capitalhumano.puesto.Puesto;

@Service
public class EvaluacionService {

    private static final String CARACTERES_CLAVE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LONGITUD_CLAVE = 8;
    private static final int DURACION_POR_DEFECTO = 30;
    private static final int PREGUNTAS_BLOQUE_POR_DEFECTO = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CandidatoDao candidatoDAO;
    private final EvaluacionDao evaluacionDAO;
    private final CuestionarioDao cuestionarioDAO;
    private final ConsultorDAO consultorDAO;

    public EvaluacionService(CandidatoDao candidatoDAO,
                             EvaluacionDao evaluacionDAO,
                             CuestionarioDao cuestionarioDAO,
                             ConsultorDAO consultorDAO) {
        this.candidatoDAO = candidatoDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.consultorDAO = consultorDAO;
    }

    @Transactional(readOnly = true)
    public PaginaCandidatosDTO buscarCandidatos(String nombre, String apellido, Long nroCandidato, int pagina, int tamanio) {
        boolean sinFiltros = (nombre == null || nombre.isBlank())
                && (apellido == null || apellido.isBlank())
                && nroCandidato == null;
        if (sinFiltros) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "FILTROS_REQUERIDOS",
                    "Ingrese al menos un parámetro de búsqueda.");
        }

        int pagSegura = Math.max(pagina, 0);
        int tamSeguro = tamanio <= 0 ? 10 : Math.min(tamanio, 50);

        List<CandidatoResumenDTO> items = candidatoDAO
                .buscarFiltrados(nombre, apellido, nroCandidato, pagSegura, tamSeguro)
                .stream()
                .map(CandidatoResumenDTO::desdeEntidad)
                .toList();

        long total = candidatoDAO.contarFiltrados(nombre, apellido, nroCandidato);
        int totalPaginas = (int) Math.ceil((double) total / tamSeguro);

        return new PaginaCandidatosDTO(items, pagSegura, tamSeguro, total, totalPaginas);
    }

    @Transactional(readOnly = true)
    public void validarCandidatosDisponibles(List<Long> idsCandidatos) {
        if (idsCandidatos == null || idsCandidatos.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "CANDIDATOS_REQUERIDOS",
                    "Debe seleccionar al menos un candidato.");
        }

        List<Cuestionario> activos = cuestionarioDAO.buscarActivosOEnProcesoPorCandidatos(idsCandidatos);
        if (!activos.isEmpty()) {
            String nombres = activos.stream()
                    .map(c -> c.getCandidato().getNombre() + " " + c.getCandidato().getApellido())
                    .distinct()
                    .collect(Collectors.joining(", "));
            throw new NegocioException(HttpStatus.CONFLICT, "CANDIDATOS_CON_CUESTIONARIO_ACTIVO",
                    "Los siguientes candidatos tienen cuestionarios activos o en proceso: " + nombres);
        }
    }

    @Transactional(readOnly = true)
    public List<PuestoEvaluacionDTO> listarPuestosDisponibles() {
        return evaluacionDAO.listarPuestosActivos().stream()
                .map(p -> new PuestoEvaluacionDTO(
                        p.getId(),
                        p.getCodigo(),
                        p.getNombre(),
                        p.getEmpresa().getNombre(),
                        p.getCompetencias().stream()
                                .map(cp -> new PuestoEvaluacionDTO.CompetenciaRequeridaDTO(
                                        cp.getCompetencia().getId(),
                                        cp.getCompetencia().getNombre(),
                                        cp.getPonderacionRequerida()))
                                .toList()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public PuestoEvaluacionDTO validarPuestoParaEvaluar(Long idPuesto) {
        Puesto puesto = evaluacionDAO.buscarPuestoConCompetencias(idPuesto)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "PUESTO_NO_ENCONTRADO",
                        "El puesto seleccionado no existe o está dado de baja."));

        if (puesto.getCompetencias().isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "PUESTO_SIN_COMPETENCIAS",
                    "El puesto seleccionado no tiene competencias asociadas.");
        }

        List<String> competenciasInvalidas = new ArrayList<>();
        for (CompetenciaPuesto cp : puesto.getCompetencias()) {
            Competencia comp = cp.getCompetencia();
            if (comp.getFechaBaja() != null || !cumpleCondicionesEvaluacion(comp)) {
                competenciasInvalidas.add(comp.getNombre() + " (" + cp.getPonderacionRequerida() + ")");
            }
        }

        if (!competenciasInvalidas.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "COMPETENCIAS_NO_EVALUABLES",
                    "Las siguientes competencias no cumplen las condiciones para ser evaluadas: "
                            + String.join(", ", competenciasInvalidas));
        }

        return new PuestoEvaluacionDTO(
                puesto.getId(),
                puesto.getCodigo(),
                puesto.getNombre(),
                puesto.getEmpresa().getNombre(),
                puesto.getCompetencias().stream()
                        .map(cp -> new PuestoEvaluacionDTO.CompetenciaRequeridaDTO(
                                cp.getCompetencia().getId(),
                                cp.getCompetencia().getNombre(),
                                cp.getPonderacionRequerida()))
                        .toList()
        );
    }

    @Transactional
    public EvaluacionCreadaDTO crearEvaluacion(CrearEvaluacionDTO dto, String nombreUsuarioConsultor) {
        validarCandidatosDisponibles(dto.idsCandidatos());
        validarPuestoParaEvaluar(dto.idPuesto());

        Puesto puesto = evaluacionDAO.buscarPuestoConCompetencias(dto.idPuesto())
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "PUESTO_NO_ENCONTRADO",
                        "El puesto seleccionado no existe."));

        Consultor consultor = consultorDAO.findByNombreUsuario(nombreUsuarioConsultor)
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "CONSULTOR_NO_ENCONTRADO",
                        "No se encontró el consultor autenticado."));

        List<Long> idsUnicos = dto.idsCandidatos().stream().distinct().toList();
        List<Candidato> candidatos = candidatoDAO.buscarPorIds(idsUnicos);
        if (candidatos.size() != idsUnicos.size()) {
            throw new NegocioException(HttpStatus.NOT_FOUND, "CANDIDATO_NO_ENCONTRADO",
                    "Uno o más candidatos seleccionados no existen.");
        }

        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPuesto(puesto);
        evaluacion.setConsultor(consultor);
        evaluacion.setCodigo(generarCodigoEvaluacionUnico());
        evaluacion.setFechaCreacion(LocalDate.now());
        evaluacion.setFechaCierre(dto.fechaCierre() != null ? dto.fechaCierre() : LocalDate.now().plusDays(7));
        evaluacion.setDuracionEnMinutos(dto.duracionEnMinutos() != null ? dto.duracionEnMinutos() : DURACION_POR_DEFECTO);
        evaluacion.setCantPreguntasPorBloque(
                dto.cantPreguntasPorBloque() != null ? dto.cantPreguntasPorBloque() : PREGUNTAS_BLOQUE_POR_DEFECTO);

        List<EvaluacionCreadaDTO.CandidatoClaveDTO> clavesGeneradas = new ArrayList<>();

        for (Candidato candidato : candidatos) {
            Cuestionario cuestionario = new Cuestionario();
            cuestionario.setEvaluacion(evaluacion);
            cuestionario.setCandidato(candidato);
            cuestionario.setClaveIngreso(generarClaveIngresoUnica());
            cuestionario.setEstado(EstadoCuestionario.ACTIVO);
            cuestionario.setCantidadAccesos(0);
            evaluacion.getCuestionarios().add(cuestionario);
        }

        Evaluacion guardada = evaluacionDAO.guardar(evaluacion);

        for (Cuestionario c : guardada.getCuestionarios()) {
            Candidato cand = c.getCandidato();
            clavesGeneradas.add(new EvaluacionCreadaDTO.CandidatoClaveDTO(
                    c.getId(),
                    cand.getId(),
                    cand.getNroCandidato(),
                    cand.getTipoDocumento(),
                    cand.getNroDocumento(),
                    cand.getNombre(),
                    cand.getApellido(),
                    c.getClaveIngreso()
            ));
        }

        return new EvaluacionCreadaDTO(
                guardada.getId(),
                guardada.getCodigo(),
                puesto.getNombre(),
                puesto.getEmpresa().getNombre(),
                guardada.getFechaCreacion(),
                guardada.getDuracionEnMinutos(),
                guardada.getCantPreguntasPorBloque(),
                clavesGeneradas
        );
    }

    @Transactional(readOnly = true)
    public ArchivoExportado exportarClavesExcel(Long idEvaluacion) {
        Evaluacion evaluacion = evaluacionDAO.buscarPorId(idEvaluacion)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "EVALUACION_NO_ENCONTRADA",
                        "No existe la evaluación solicitada."));

        StringBuilder sb = new StringBuilder();
        sb.append("Apellido\tNombre\tTipo Documento\tNro Documento\tNro Candidato\tClave de Ingreso\n");
        for (Cuestionario c : evaluacion.getCuestionarios()) {
            Candidato cand = c.getCandidato();
            sb.append(cand.getApellido()).append('\t')
              .append(cand.getNombre()).append('\t')
              .append(cand.getTipoDocumento()).append('\t')
              .append(cand.getNroDocumento()).append('\t')
              .append(cand.getNroCandidato()).append('\t')
              .append(c.getClaveIngreso()).append('\n');
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm"));
        String nombrePuestoLimpio = evaluacion.getPuesto().getNombre().replaceAll("[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑ_-]", "_");
        String nombreArchivo = timestamp + "-" + nombrePuestoLimpio + ".xls";

        byte[] contenido = ("\uFEFF" + sb).getBytes(StandardCharsets.UTF_8);
        return new ArchivoExportado(nombreArchivo, contenido);
    }

    private boolean cumpleCondicionesEvaluacion(Competencia competencia) {
        List<Factor> factoresActivos = competencia.getFactores().stream()
                .filter(f -> f.getFechaBaja() == null)
                .toList();
        if (factoresActivos.isEmpty()) {
            return false;
        }
        for (Factor factor : factoresActivos) {
            List<Pregunta> preguntasActivas = evaluacionDAO.listarPreguntasActivasPorFactor(factor.getId());
            if (preguntasActivas.size() >= 2) {
                return true;
            }
        }
        return false;
    }

    private String generarClaveIngresoUnica() {
        String clave;
        do {
            clave = generarCadenaAleatoria(LONGITUD_CLAVE);
        } while (cuestionarioDAO.existeClaveIngreso(clave));
        return clave;
    }

    private String generarCodigoEvaluacionUnico() {
        String codigo;
        do {
            codigo = "EV-" + generarCadenaAleatoria(6);
        } while (evaluacionDAO.existeCodigo(codigo));
        return codigo;
    }

    private String generarCadenaAleatoria(int longitud) {
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            sb.append(CARACTERES_CLAVE.charAt(RANDOM.nextInt(CARACTERES_CLAVE.length())));
        }
        return sb.toString();
    }

    public record ArchivoExportado(String nombreArchivo, byte[] contenido) {}
}
