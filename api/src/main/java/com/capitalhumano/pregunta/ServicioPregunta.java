package com.capitalhumano.pregunta;

import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import com.capitalhumano.auth.ServicioAuditoria;
import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.catalogo.FactorDAO;
import com.capitalhumano.common.NegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de preguntas: CU 20 (gestionar), 21 (alta), 22 (modificar) y 23 (baja). */
@Service
public class ServicioPregunta {

    /** Observación de los CU 21 y 22: las ponderaciones de las opciones deben sumar 10. */
    static final int SUMA_PONDERACIONES = 10;

    private final PreguntaDAO preguntaDAO;
    private final FactorDAO factorDAO;
    private final ConsultorDAO consultorDAO;
    private final ServicioAuditoria servicioAuditoria;

    public ServicioPregunta(PreguntaDAO preguntaDAO, FactorDAO factorDAO,
                            ConsultorDAO consultorDAO, ServicioAuditoria servicioAuditoria) {
        this.preguntaDAO = preguntaDAO;
        this.factorDAO = factorDAO;
        this.consultorDAO = consultorDAO;
        this.servicioAuditoria = servicioAuditoria;
    }

    /** Todas las preguntas activas por nombre. Lo usa el combo de la pantalla de opciones (CU 24/29). */
    @Transactional(readOnly = true)
    public List<PreguntaResumenDTO> listarActivas() {
        return preguntaDAO.findByFechaBajaIsNullOrderByNombreAsc().stream()
                .map(PreguntaResumenDTO::desde)
                .toList();
    }

    /**
     * CU 20, pasos 3 y 4: el actor ingresa al menos uno de los criterios (competencia, factor,
     * nombre) y el sistema lista las preguntas activas que coinciden. El nombre se busca con "contiene".
     */
    @Transactional(readOnly = true)
    public List<PreguntaResumenDTO> buscarPreguntas(Long idCompetencia, Long idFactor, String nombre) {
        String nombreBuscado = normalizar(nombre);
        if (idCompetencia == null && idFactor == null && (nombreBuscado == null || nombreBuscado.isEmpty())) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "SIN_CRITERIOS",
                    "Ingresá al menos uno de los criterios de búsqueda: competencia, factor o nombre de pregunta");
        }
        return preguntaDAO.buscarFiltrado(idCompetencia, idFactor, nombreBuscado == null ? "" : nombreBuscado)
                .stream()
                .map(PreguntaResumenDTO::desde)
                .toList();
    }

    /** Datos de una pregunta activa para la pantalla de modificación (CU 22, paso 1). */
    @Transactional(readOnly = true)
    public PreguntaDetalleDTO obtenerPreguntaPorId(Long id) {
        return PreguntaDetalleDTO.desde(buscarPreguntaActiva(id));
    }

    /** CU 21: alta de pregunta. Flujos 2.C (nombre y/o texto ya existen en el factor) y observación de ponderaciones. */
    @Transactional
    public PreguntaDetalleDTO darDeAltaPregunta(AltaPreguntaDTO datos) {
        Factor factor = buscarFactorActivo(datos.idFactor());
        String nombre = normalizar(datos.nombre());
        String texto = normalizar(datos.texto());

        validarPonderacionesOpciones(datos.opciones());
        validarUnicidad(nombre, texto, factor, null);

        Pregunta pregunta = new Pregunta();
        pregunta.setFactor(factor);
        pregunta.setNombre(nombre);
        pregunta.setTexto(texto);
        pregunta.setDescripcion(normalizarOpcional(datos.descripcion()));
        pregunta.setTipo(Optional.ofNullable(datos.tipo()).orElse(TipoPregunta.OPCION_SIMPLE));
        pregunta.setFechaModificacion(LocalDateTime.now());
        ordenadas(datos.opciones()).forEach(o -> pregunta.getOpciones().add(nuevaOpcion(pregunta, o)));
        preguntaDAO.save(pregunta);

        return PreguntaDetalleDTO.desde(pregunta);
    }

    /**
     * CU 22: modificación de pregunta. Competencia y factor no cambian (son de sólo lectura).
     * Las opciones se emparejan por orden: las que siguen se actualizan, las nuevas se agregan y
     * las que se quitaron se borran, salvo que ya figuren en un cuestionario (la base las referencia).
     */
    @Transactional
    public PreguntaDetalleDTO modificarPregunta(Long id, ModificarPreguntaDTO datos) {
        Pregunta pregunta = buscarPreguntaActiva(id);
        String nombre = normalizar(datos.nombre());
        String texto = normalizar(datos.texto());

        validarPonderacionesOpciones(datos.opciones());
        validarUnicidad(nombre, texto, pregunta.getFactor(), pregunta.getId());

        pregunta.setNombre(nombre);
        pregunta.setTexto(texto);
        pregunta.setDescripcion(normalizarOpcional(datos.descripcion()));
        reemplazarOpciones(pregunta, datos.opciones());
        pregunta.setVersion(pregunta.getVersion() + 1);
        pregunta.setFechaModificacion(LocalDateTime.now());
        preguntaDAO.save(pregunta);

        return PreguntaDetalleDTO.desde(pregunta);
    }

    /**
     * CU 23: baja lógica de la pregunta (queda con fecha de baja) y registro de auditoría con el
     * consultor que la eliminó y la fecha y hora (requerimiento especial del CU).
     */
    @Transactional
    public void darDeBajaPregunta(Long idPregunta, String usuarioConsultor) {
        Pregunta pregunta = buscarPreguntaActiva(idPregunta);
        Consultor consultor = consultorDAO.findByNombreUsuario(usuarioConsultor)
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO",
                        "No se pudo identificar al consultor que realiza la baja. Iniciá sesión nuevamente"));

        pregunta.setFechaBaja(LocalDate.now());
        preguntaDAO.save(pregunta);
        servicioAuditoria.registrarBaja(pregunta, consultor);
    }

    /**
     * Observación (1) de los CU 21 y 22: la validación de existencia se hace tanto por el nombre
     * como por el texto de la pregunta, dentro de la misma competencia y factor. Informa los dos
     * conflictos juntos. Al modificar no se cuenta a la propia pregunta (idExcluido).
     */
    private void validarUnicidad(String nombre, String texto, Factor factor, Long idExcluido) {
        Long idFactor = factor.getId();
        boolean nombreRepetido = idExcluido == null
                ? preguntaDAO.existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNull(idFactor, nombre)
                : preguntaDAO.existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNullAndIdNot(idFactor, nombre, idExcluido);
        boolean textoRepetido = idExcluido == null
                ? preguntaDAO.existsByFactorIdAndTextoIgnoreCaseAndFechaBajaIsNull(idFactor, texto)
                : preguntaDAO.existsByFactorIdAndTextoIgnoreCaseAndFechaBajaIsNullAndIdNot(idFactor, texto, idExcluido);

        String ubicacion = " en el factor " + factor.getNombre() + " de la competencia " + factor.getCompetencia().getNombre();
        List<String> conflictos = new ArrayList<>();
        if (nombreRepetido) {
            conflictos.add("Ya existe una pregunta con el nombre " + nombre + ubicacion);
        }
        if (textoRepetido) {
            conflictos.add("Ya existe una pregunta con el mismo texto" + ubicacion);
        }
        if (!conflictos.isEmpty()) {
            throw new NegocioException(HttpStatus.CONFLICT, "PREGUNTA_DUPLICADA", String.join(". ", conflictos));
        }
    }

    /**
     * Observación de los CU 21 y 22: las ponderaciones son siempre 0 o positivas y suman 10.
     * También controla que haya al menos 2 opciones (diagrama: Pregunta 1 *-- 2..* Opcion) y que
     * no se repitan el orden ni el texto. Junta todos los problemas en un solo mensaje.
     */
    private void validarPonderacionesOpciones(List<OpcionPreguntaDTO> opciones) {
        List<String> problemas = new ArrayList<>();
        if (opciones == null || opciones.size() < 2) {
            problemas.add("La pregunta debe tener al menos 2 opciones de respuesta");
        } else {
            opciones.stream()
                    .filter(o -> o.ponderacion() != null && o.ponderacion() < 0)
                    .map(o -> "La ponderación de la opción " + o.ordenVisualizacion() + " no puede ser negativa")
                    .forEach(problemas::add);

            int suma = opciones.stream()
                    .map(OpcionPreguntaDTO::ponderacion)
                    .filter(p -> p != null)
                    .mapToInt(Integer::intValue)
                    .sum();
            if (suma != SUMA_PONDERACIONES) {
                problemas.add("Las ponderaciones de las opciones deben sumar " + SUMA_PONDERACIONES + " y suman " + suma);
            }

            repetidos(opciones, OpcionPreguntaDTO::ordenVisualizacion)
                    .forEach(orden -> problemas.add("El orden " + orden + " está repetido en las opciones"));
            repetidos(opciones, o -> normalizar(o.texto()))
                    .forEach(textoOpcion -> problemas.add("La opción " + textoOpcion + " está repetida"));
        }
        if (!problemas.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "OPCIONES_INVALIDAS", String.join(". ", problemas));
        }
    }

    /** Valores que aparecen más de una vez en las opciones, según la clave indicada. */
    private static <K> Set<K> repetidos(List<OpcionPreguntaDTO> opciones, Function<OpcionPreguntaDTO, K> clave) {
        Set<K> vistos = new HashSet<>();
        return opciones.stream()
                .map(clave)
                .filter(k -> k != null && !vistos.add(k))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /** Aplica la grilla de opciones del CU 22 sobre las opciones actuales, emparejando por orden. */
    private void reemplazarOpciones(Pregunta pregunta, List<OpcionPreguntaDTO> nuevas) {
        Map<Integer, OpcionPreguntaDTO> porOrden = nuevas.stream()
                .collect(Collectors.toMap(OpcionPreguntaDTO::ordenVisualizacion, Function.identity()));

        List<Opcion> quitadas = pregunta.getOpciones().stream()
                .filter(o -> !porOrden.containsKey(o.getOrdenVisualizacion()))
                .toList();
        List<String> enUso = quitadas.stream()
                .filter(o -> o.getId() != null && preguntaDAO.opcionUsadaEnCuestionarios(o.getId()))
                .map(o -> "La opción " + o.getTexto() + " no se puede quitar porque ya fue usada en cuestionarios")
                .toList();
        if (!enUso.isEmpty()) {
            throw new NegocioException(HttpStatus.CONFLICT, "OPCION_EN_USO", String.join(". ", enUso));
        }
        pregunta.getOpciones().removeAll(quitadas);

        Map<Integer, Opcion> actuales = pregunta.getOpciones().stream()
                .collect(Collectors.toMap(Opcion::getOrdenVisualizacion, Function.identity()));
        for (OpcionPreguntaDTO dato : ordenadas(nuevas)) {
            Opcion existente = actuales.get(dato.ordenVisualizacion());
            if (existente == null) {
                pregunta.getOpciones().add(nuevaOpcion(pregunta, dato));
            } else {
                existente.setTexto(normalizar(dato.texto()));
                existente.setPonderacion(dato.ponderacion());
            }
        }
        pregunta.getOpciones().sort(Comparator.comparing(Opcion::getOrdenVisualizacion));
    }

    private static List<OpcionPreguntaDTO> ordenadas(List<OpcionPreguntaDTO> opciones) {
        return opciones.stream().sorted(Comparator.comparing(OpcionPreguntaDTO::ordenVisualizacion)).toList();
    }

    private static Opcion nuevaOpcion(Pregunta pregunta, OpcionPreguntaDTO dato) {
        Opcion opcion = new Opcion();
        opcion.setPregunta(pregunta);
        opcion.setOrdenVisualizacion(dato.ordenVisualizacion());
        opcion.setPonderacion(dato.ponderacion());
        opcion.setTexto(normalizar(dato.texto()));
        return opcion;
    }

    private Pregunta buscarPreguntaActiva(Long id) {
        return preguntaDAO.buscarActivaPorId(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "PREGUNTA_INEXISTENTE",
                        "La pregunta seleccionada no existe o fue dada de baja"));
    }

    /** El factor tiene que estar activo y pertenecer a una competencia activa. */
    private Factor buscarFactorActivo(Long idFactor) {
        return factorDAO.findById(idFactor)
                .filter(f -> f.getFechaBaja() == null && f.getCompetencia().getFechaBaja() == null)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "FACTOR_INEXISTENTE",
                        "El factor seleccionado no existe o fue dado de baja"));
    }

    /** Requerimiento especial del CU: los datos literales se guardan siempre en mayúsculas. */
    private static String normalizar(String texto) {
        return texto == null ? null : texto.trim().toUpperCase();
    }

    /** La descripción es opcional: si viene vacía se guarda null. */
    private static String normalizarOpcional(String texto) {
        String normalizado = normalizar(texto);
        return normalizado == null || normalizado.isEmpty() ? null : normalizado;
    }
}
