package com.capitalhumano.cuestionario;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.capitalhumano.catalogo.Competencia;
import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.common.NegocioException;
import com.capitalhumano.evaluacion.Evaluacion;
import com.capitalhumano.evaluacion.EvaluacionDao;
import com.capitalhumano.pregunta.Opcion;
import com.capitalhumano.pregunta.Pregunta;
import com.capitalhumano.pregunta.TipoPregunta;
import com.capitalhumano.puesto.CompetenciaPuesto;
import com.capitalhumano.puesto.Puesto;

@Service
public class CuestionarioService {

    private static final int MAX_ACCESOS_PERMITIDOS = 5;
    private static final String INSTRUCCIONES_CUESTIONARIO =
            "Lea atentamente cada pregunta antes de responder. "
            + "Debe contestar todas las preguntas de cada bloque para avanzar al siguiente paso. "
            + "Una vez confirmado un bloque no podrá volver atrás. "
            + "Dispone de un tiempo máximo continuo desde el inicio para completar todo el cuestionario.";

    private final CuestionarioDao cuestionarioDao;
    private final EvaluacionDao evaluacionDao;
    private final CuestionarioRepository cuestionarioRepository;

    public CuestionarioService(CuestionarioDao cuestionarioDao,
                               EvaluacionDao evaluacionDao,
                               CuestionarioRepository cuestionarioRepository) {
        this.cuestionarioDao = cuestionarioDao;
        this.evaluacionDao = evaluacionDao;
        this.cuestionarioRepository = cuestionarioRepository;
    }

    @Transactional
    public EstadoIngresoCuestionarioDTO ingresarCuestionario(IngresoCuestionarioDTO dto) {
        String claveNormalizada = dto.claveIngreso().trim().toUpperCase();
        String nroDocNormalizado = dto.nroDocumento().trim().toUpperCase();

        Cuestionario cuestionario = cuestionarioDao
                .buscarPorCredenciales(dto.tipoDocumento(), nroDocNormalizado, claveNormalizada)
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS",
                        "Los datos del candidato o la clave de ingreso son incorrectos."));

        if (cuestionario.getEstado() != EstadoCuestionario.ACTIVO
                && cuestionario.getEstado() != EstadoCuestionario.EN_PROCESO) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "CUESTIONARIO_NO_DISPONIBLE",
                    "El cuestionario se encuentra en estado " + cuestionario.getEstado() + " y no puede realizarse.");
        }

        LocalDateTime ahora = LocalDateTime.now();

        if (cuestionario.getCantidadAccesos() >= MAX_ACCESOS_PERMITIDOS) {
            cuestionario.setEstado(EstadoCuestionario.INCOMPLETO);
            cuestionario.setFechaHoraFin(ahora);
            cuestionarioDao.guardar(cuestionario);
            throw new NegocioException(HttpStatus.BAD_REQUEST, "MAXIMO_ACCESOS_SUPERADO",
                    "Se ha superado la cantidad máxima de accesos permitidos. El cuestionario pasó a estado INCOMPLETO.");
        }

        Evaluacion evaluacion = cuestionario.getEvaluacion();

        if (cuestionario.getEstado() == EstadoCuestionario.ACTIVO
                && evaluacion.getFechaCierre() != null
                && LocalDate.now().isAfter(evaluacion.getFechaCierre())) {
            cuestionario.setEstado(EstadoCuestionario.SIN_CONTESTAR);
            cuestionario.setFechaHoraFin(ahora);
            cuestionarioDao.guardar(cuestionario);
            throw new NegocioException(HttpStatus.BAD_REQUEST, "TIEMPO_ACTIVO_SUPERADO",
                    "Se ha superado la fecha límite para iniciar el cuestionario. Estado: SIN_CONTESTAR.");
        }

        if (cuestionario.getEstado() == EstadoCuestionario.EN_PROCESO
                && superoTiempoMaximo(cuestionario, ahora)) {
            cuestionario.setEstado(EstadoCuestionario.INCOMPLETO);
            cuestionario.setFechaHoraFin(ahora);
            cuestionarioDao.guardar(cuestionario);
            throw new NegocioException(HttpStatus.BAD_REQUEST, "TIEMPO_MAXIMO_SUPERADO",
                    "Se ha superado el tiempo máximo para completar el cuestionario. Estado: INCOMPLETO.");
        }

        cuestionario.setCantidadAccesos(cuestionario.getCantidadAccesos() + 1);
        cuestionario.setUltimoIngreso(ahora);
        cuestionarioDao.guardar(cuestionario);

        BloqueCuestionarioDTO bloquePendiente = null;
        if (cuestionario.getEstado() == EstadoCuestionario.EN_PROCESO) {
            Bloque siguiente = obtenerPrimerBloquePendiente(cuestionario);
            if (siguiente != null) {
                bloquePendiente = mapearBloque(cuestionario, siguiente);
            }
        }

        return new EstadoIngresoCuestionarioDTO(
                cuestionario.getId(),
                cuestionario.getCandidato().getNombre(),
                cuestionario.getCandidato().getApellido(),
                evaluacion.getPuesto().getNombre(),
                evaluacion.getPuesto().getEmpresa().getNombre(),
                cuestionario.getEstado(),
                evaluacion.getDuracionEnMinutos(),
                cuestionario.getFechaHoraInicio(),
                INSTRUCCIONES_CUESTIONARIO,
                bloquePendiente
        );
    }

    @Transactional
    public BloqueCuestionarioDTO iniciarCuestionario(Long idCuestionario) {
        Cuestionario cuestionario = cuestionarioDao.buscarPorId(idCuestionario)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "CUESTIONARIO_NO_ENCONTRADO",
                        "No existe el cuestionario solicitado."));

        LocalDateTime ahora = LocalDateTime.now();

        if (cuestionario.getEstado() == EstadoCuestionario.EN_PROCESO) {
            if (superoTiempoMaximo(cuestionario, ahora)) {
                cuestionario.setEstado(EstadoCuestionario.INCOMPLETO);
                cuestionario.setFechaHoraFin(ahora);
                cuestionarioDao.guardar(cuestionario);
                throw new NegocioException(HttpStatus.BAD_REQUEST, "TIEMPO_MAXIMO_SUPERADO",
                        "Se ha superado el tiempo máximo para completar el cuestionario.");
            }
            Bloque pendiente = obtenerPrimerBloquePendiente(cuestionario);
            if (pendiente == null) {
                throw new NegocioException(HttpStatus.BAD_REQUEST, "SIN_BLOQUES_PENDIENTES",
                        "No quedan bloques pendientes por responder.");
            }
            return mapearBloque(cuestionario, pendiente);
        }

        if (cuestionario.getEstado() != EstadoCuestionario.ACTIVO) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "CUESTIONARIO_NO_ACTIVO",
                    "El cuestionario no se encuentra en estado ACTIVO.");
        }

        Evaluacion evaluacion = cuestionario.getEvaluacion();
        if (evaluacion.getFechaCierre() != null && LocalDate.now().isAfter(evaluacion.getFechaCierre())) {
            cuestionario.setEstado(EstadoCuestionario.SIN_CONTESTAR);
            cuestionario.setFechaHoraFin(ahora);
            cuestionarioDao.guardar(cuestionario);
            throw new NegocioException(HttpStatus.BAD_REQUEST, "TIEMPO_ACTIVO_SUPERADO",
                    "Se ha superado la fecha límite para iniciar el cuestionario.");
        }

        Puesto puesto = evaluacionDao.buscarPuestoConCompetencias(evaluacion.getPuesto().getId())
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "PUESTO_NO_ENCONTRADO",
                        "No se encontró el puesto asociado a la evaluación."));

        List<Pregunta> preguntasSeleccionadas = seleccionarPreguntasAleatorias(puesto);
        if (preguntasSeleccionadas.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "SIN_PREGUNTAS_DISPONIBLES",
                    "No hay suficientes preguntas activas para armar el cuestionario.");
        }

        Collections.shuffle(preguntasSeleccionadas);

        int tamBloque = evaluacion.getCantPreguntasPorBloque();
        int nroBloque = 1;
        for (int i = 0; i < preguntasSeleccionadas.size(); i += tamBloque) {
            List<Pregunta> subLista = preguntasSeleccionadas.subList(i,
                    Math.min(i + tamBloque, preguntasSeleccionadas.size()));

            Bloque bloque = new Bloque();
            bloque.setCuestionario(cuestionario);
            bloque.setNroBloque(nroBloque++);

            int ordenPregunta = 1;
            for (Pregunta pregunta : subLista) {
                ItemPregunta itemPregunta = new ItemPregunta();
                itemPregunta.setBloque(bloque);
                itemPregunta.setPregunta(pregunta);
                itemPregunta.setOrdenVisualizacion(ordenPregunta++);

                for (Opcion opcion : pregunta.getOpciones()) {
                    ItemOpcion itemOpcion = new ItemOpcion();
                    itemOpcion.setItemPregunta(itemPregunta);
                    itemOpcion.setOpcion(opcion);
                    itemOpcion.setRespondido(false);
                    itemPregunta.getItemsOpcion().add(itemOpcion);
                }
                bloque.getItemsPregunta().add(itemPregunta);
            }
            cuestionario.getBloques().add(bloque);
        }

        cuestionario.setFechaHoraInicio(ahora);
        cuestionario.setEstado(EstadoCuestionario.EN_PROCESO);
        Cuestionario guardado = cuestionarioDao.guardar(cuestionario);

        return mapearBloque(guardado, guardado.getBloques().get(0));
    }

    @Transactional
    public Object responderBloque(Long idCuestionario, Integer nroBloque, ResponderBloqueDTO dto) {
        Cuestionario cuestionario = cuestionarioDao.buscarPorId(idCuestionario)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "CUESTIONARIO_NO_ENCONTRADO",
                        "No existe el cuestionario solicitado."));

        if (cuestionario.getEstado() != EstadoCuestionario.EN_PROCESO) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "CUESTIONARIO_NO_EN_PROCESO",
                    "El cuestionario no se encuentra en proceso.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        if (superoTiempoMaximo(cuestionario, ahora)) {
            cuestionario.setEstado(EstadoCuestionario.INCOMPLETO);
            cuestionario.setFechaHoraFin(ahora);
            cuestionarioDao.guardar(cuestionario);
            throw new NegocioException(HttpStatus.BAD_REQUEST, "TIEMPO_MAXIMO_SUPERADO",
                    "Se ha superado el tiempo máximo para completar el cuestionario. Estado: INCOMPLETO.");
        }

        Bloque bloqueActual = cuestionario.getBloques().stream()
                .filter(b -> b.getNroBloque().equals(nroBloque))
                .findFirst()
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "BLOQUE_NO_ENCONTRADO",
                        "No existe el bloque indicado en el cuestionario."));

        Map<Long, List<Long>> mapaRespuestas = new HashMap<>();
        for (RespuestaOpcionDTO r : dto.respuestas()) {
            mapaRespuestas.put(r.idItemPregunta(), r.idsItemOpcionSeleccionados());
        }

        List<Integer> preguntasSinResponder = new ArrayList<>();
        for (ItemPregunta ip : bloqueActual.getItemsPregunta()) {
            List<Long> seleccionadas = mapaRespuestas.get(ip.getId());
            if (seleccionadas == null || seleccionadas.isEmpty()) {
                preguntasSinResponder.add(ip.getOrdenVisualizacion());
            }
        }

        if (!preguntasSinResponder.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "PREGUNTAS_SIN_RESPONDER",
                    "Debe responder todas las preguntas del bloque antes de continuar. Faltan las preguntas: "
                            + preguntasSinResponder);
        }

        for (ItemPregunta ip : bloqueActual.getItemsPregunta()) {
            List<Long> seleccionadas = mapaRespuestas.get(ip.getId());
            if (ip.getPregunta().getTipo() == TipoPregunta.OPCION_SIMPLE && seleccionadas.size() > 1) {
                throw new NegocioException(HttpStatus.BAD_REQUEST, "OPCION_SIMPLE_INVALIDA",
                        "La pregunta " + ip.getOrdenVisualizacion() + " admite una única respuesta.");
            }

            Set<Long> setSeleccionadas = new HashSet<>(seleccionadas);
            double sumaPonderaciones = 0.0;
            int marcadasValidas = 0;

            for (ItemOpcion io : ip.getItemsOpcion()) {
                boolean elegida = setSeleccionadas.contains(io.getId());
                io.setRespondido(elegida);
                if (elegida) {
                    marcadasValidas++;
                    sumaPonderaciones += io.getOpcion().getPonderacion();
                }
            }

            if (marcadasValidas == 0) {
                throw new NegocioException(HttpStatus.BAD_REQUEST, "OPCION_INVALIDA",
                        "Las opciones enviadas no corresponden a la pregunta " + ip.getOrdenVisualizacion());
            }

            ip.setPuntajeObtenido(sumaPonderaciones);
        }

        Bloque siguienteBloque = cuestionario.getBloques().stream()
                .filter(b -> b.getNroBloque() > nroBloque)
                .findFirst()
                .orElse(null);

        if (siguienteBloque != null) {
            cuestionarioDao.guardar(cuestionario);
            return mapearBloque(cuestionario, siguienteBloque);
        }

        calcularYGuardarResultados(cuestionario, ahora);
        Cuestionario finalizado = cuestionarioDao.guardar(cuestionario);
        return mapearResultado(finalizado);
    }

    @Transactional(readOnly = true)
    public ResultadoCuestionarioDTO obtenerResultado(Long idCuestionario) {
        Cuestionario cuestionario = cuestionarioDao.buscarPorId(idCuestionario)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "CUESTIONARIO_NO_ENCONTRADO",
                        "No existe el cuestionario solicitado."));

        if (cuestionario.getEstado() != EstadoCuestionario.COMPLETADO) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "CUESTIONARIO_NO_COMPLETADO",
                    "El cuestionario aún no ha sido completado.");
        }

        return mapearResultado(cuestionario);
    }

    @Transactional(readOnly = true)
    public CuestionarioAccesoDTO consultar(String clave) {
        Cuestionario cuestionario = buscar(clave);
        return new CuestionarioAccesoDTO(
                cuestionario.getClaveIngreso(),
                cuestionario.getEstado().name(),
                cuestionario.getEvaluacion().getDuracionEnMinutos(),
                cuestionario.getEvaluacion().getCantPreguntasPorBloque(),
                cuestionario.getCandidato().getNombre() + " " + cuestionario.getCandidato().getApellido());
    }

    @Transactional
    public CuestionarioAccesoDTO iniciar(String clave) {
        Cuestionario cuestionario = buscar(clave);
        if (cuestionario.getEstado() == EstadoCuestionario.COMPLETADO) {
            throw new NegocioException(HttpStatus.CONFLICT, "CUESTIONARIO_COMPLETADO",
                    "Este cuestionario ya fue completado. Consultá la clave con el consultor.");
        }
        cuestionario.setEstado(EstadoCuestionario.EN_PROCESO);
        cuestionario.setFechaHoraInicio(cuestionario.getFechaHoraInicio() == null
                ? LocalDateTime.now() : cuestionario.getFechaHoraInicio());
        cuestionario.setUltimoIngreso(LocalDateTime.now());
        cuestionario.setCantidadAccesos(cuestionario.getCantidadAccesos() + 1);
        cuestionarioRepository.save(cuestionario);
        return consultar(clave);
    }

    @Transactional
    public CuestionarioAccesoDTO completar(String clave, CompletarCuestionarioDTO datos) {
        Cuestionario cuestionario = buscar(clave);
        if (datos.puntajeTotal() == null || datos.puntajeTotal() < 0 || datos.puntajeTotal() > 10) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS",
                    "No se pudo completar el cuestionario. Indicá un puntaje válido entre 0 y 10.");
        }
        cuestionario.setPuntajeTotal(datos.puntajeTotal());
        cuestionario.setEstado(EstadoCuestionario.COMPLETADO);
        cuestionario.setFechaHoraFin(LocalDateTime.now());
        cuestionario.setUltimoIngreso(LocalDateTime.now());
        cuestionarioRepository.save(cuestionario);
        return consultar(clave);
    }

    private Cuestionario buscar(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "CLAVE_INVALIDA",
                    "Ingresá la clave de cuestionario completa para continuar.");
        }
        return cuestionarioRepository.findByClaveIngreso(clave.trim())
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "CUESTIONARIO_INEXISTENTE",
                        "No se encontró un cuestionario con esa clave. Revisá la clave y volvé a intentar."));
    }

    private List<Pregunta> seleccionarPreguntasAleatorias(Puesto puesto) {
        List<Pregunta> resultado = new ArrayList<>();
        for (CompetenciaPuesto cp : puesto.getCompetencias()) {
            Competencia comp = cp.getCompetencia();
            if (comp.getFechaBaja() != null) {
                continue;
            }
            for (Factor factor : comp.getFactores()) {
                if (factor.getFechaBaja() != null) {
                    continue;
                }
                List<Pregunta> activas = evaluacionDao.listarPreguntasActivasPorFactor(factor.getId());
                if (activas.size() >= 2) {
                    List<Pregunta> copiaMezclada = new ArrayList<>(activas);
                    Collections.shuffle(copiaMezclada);
                    resultado.add(copiaMezclada.get(0));
                    resultado.add(copiaMezclada.get(1));
                }
            }
        }
        return resultado;
    }

    private void calcularYGuardarResultados(Cuestionario cuestionario, LocalDateTime fechaFin) {
        Map<Long, List<ItemPregunta>> itemsPorFactor = new HashMap<>();
        Map<Long, Factor> mapaFactores = new HashMap<>();
        Map<Long, Competencia> mapaCompetencias = new HashMap<>();
        Map<Long, List<Factor>> factoresPorCompetencia = new HashMap<>();

        for (Bloque bloque : cuestionario.getBloques()) {
            for (ItemPregunta ip : bloque.getItemsPregunta()) {
                Factor factor = ip.getPregunta().getFactor();
                Competencia comp = factor.getCompetencia();

                itemsPorFactor.computeIfAbsent(factor.getId(), k -> new ArrayList<>()).add(ip);
                mapaFactores.putIfAbsent(factor.getId(), factor);
                mapaCompetencias.putIfAbsent(comp.getId(), comp);
                factoresPorCompetencia.computeIfAbsent(comp.getId(), k -> new ArrayList<>());
                if (factoresPorCompetencia.get(comp.getId()).stream().noneMatch(f -> f.getId().equals(factor.getId()))) {
                    factoresPorCompetencia.get(comp.getId()).add(factor);
                }
            }
        }

        cuestionario.getPuntajesCompetencia().clear();
        double sumaTotalCompetencias = 0.0;
        int cantidadCompetencias = 0;

        for (Map.Entry<Long, List<Factor>> entry : factoresPorCompetencia.entrySet()) {
            Competencia competencia = mapaCompetencias.get(entry.getKey());
            List<Factor> factoresEvaluados = entry.getValue();

            PuntajeCompetencia pc = new PuntajeCompetencia();
            pc.setCuestionario(cuestionario);
            pc.setCompetencia(competencia);

            double sumaTotalesFactores = 0.0;

            for (Factor factor : factoresEvaluados) {
                List<ItemPregunta> preguntasFactor = itemsPorFactor.getOrDefault(factor.getId(), List.of());
                double sumaPonderacionesFactor = preguntasFactor.stream()
                        .mapToDouble(ip -> ip.getPuntajeObtenido() != null ? ip.getPuntajeObtenido() : 0.0)
                        .sum();

                double totalFactor = sumaPonderacionesFactor / 2.0;
                sumaTotalesFactores += totalFactor;

                PuntajeFactor pf = new PuntajeFactor();
                pf.setPuntajeCompetencia(pc);
                pf.setFactor(factor);
                pf.setPuntaje(totalFactor);
                pc.getPuntajesFactor().add(pf);
            }

            double totalCompetencia = factoresEvaluados.isEmpty()
                    ? 0.0
                    : sumaTotalesFactores / factoresEvaluados.size();

            pc.setPuntaje(totalCompetencia);
            cuestionario.getPuntajesCompetencia().add(pc);

            sumaTotalCompetencias += totalCompetencia;
            cantidadCompetencias++;
        }

        double puntajeTotal = cantidadCompetencias == 0 ? 0.0 : sumaTotalCompetencias / cantidadCompetencias;
        cuestionario.setPuntajeTotal(puntajeTotal);
        cuestionario.setFechaHoraFin(fechaFin);
        cuestionario.setEstado(EstadoCuestionario.COMPLETADO);
    }

    private boolean superoTiempoMaximo(Cuestionario cuestionario, LocalDateTime ahora) {
        if (cuestionario.getFechaHoraInicio() == null) {
            return false;
        }
        long minutosTranscurridos = Duration.between(cuestionario.getFechaHoraInicio(), ahora).toMinutes();
        return minutosTranscurridos > cuestionario.getEvaluacion().getDuracionEnMinutos();
    }

    private Bloque obtenerPrimerBloquePendiente(Cuestionario cuestionario) {
        for (Bloque bloque : cuestionario.getBloques()) {
            boolean bloqueRespondido = bloque.getItemsPregunta().stream()
                    .allMatch(ip -> ip.getPuntajeObtenido() != null);
            if (!bloqueRespondido) {
                return bloque;
            }
        }
        return null;
    }

    private BloqueCuestionarioDTO mapearBloque(Cuestionario cuestionario, Bloque bloque) {
        List<BloqueCuestionarioDTO.PreguntaBloqueDTO> preguntasDto = bloque.getItemsPregunta().stream()
                .map(ip -> new BloqueCuestionarioDTO.PreguntaBloqueDTO(
                        ip.getId(),
                        ip.getOrdenVisualizacion(),
                        ip.getPregunta().getTexto(),
                        ip.getPregunta().getDescripcion(),
                        ip.getPregunta().getTipo(),
                        ip.getItemsOpcion().stream()
                                .map(io -> new BloqueCuestionarioDTO.OpcionBloqueDTO(
                                        io.getId(),
                                        io.getOpcion().getOrdenVisualizacion(),
                                        io.getOpcion().getTexto(),
                                        io.getRespondido()))
                                .toList()
                ))
                .toList();

        return new BloqueCuestionarioDTO(
                cuestionario.getId(),
                cuestionario.getEstado(),
                bloque.getNroBloque(),
                cuestionario.getBloques().size(),
                cuestionario.getEvaluacion().getDuracionEnMinutos(),
                cuestionario.getFechaHoraInicio(),
                preguntasDto
        );
    }

    private ResultadoCuestionarioDTO mapearResultado(Cuestionario cuestionario) {
        List<ResultadoCuestionarioDTO.ResultadoCompetenciaDTO> comps = cuestionario.getPuntajesCompetencia().stream()
                .map(pc -> new ResultadoCuestionarioDTO.ResultadoCompetenciaDTO(
                        pc.getCompetencia().getNombre(),
                        pc.getPuntaje(),
                        pc.getPuntajesFactor().stream()
                                .map(pf -> new ResultadoCuestionarioDTO.ResultadoFactorDTO(
                                        pf.getFactor().getNombre(),
                                        pf.getPuntaje()))
                                .toList()
                ))
                .toList();

        return new ResultadoCuestionarioDTO(
                cuestionario.getId(),
                cuestionario.getEstado(),
                cuestionario.getFechaHoraInicio(),
                cuestionario.getFechaHoraFin(),
                cuestionario.getPuntajeTotal(),
                comps
        );
    }
}