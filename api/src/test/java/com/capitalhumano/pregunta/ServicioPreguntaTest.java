package com.capitalhumano.pregunta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import com.capitalhumano.auth.ServicioAuditoria;
import com.capitalhumano.catalogo.Competencia;
import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.catalogo.FactorDAO;
import com.capitalhumano.common.NegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class ServicioPreguntaTest {

    @Mock
    private PreguntaDAO preguntaDAO;

    @Mock
    private FactorDAO factorDAO;

    @Mock
    private ConsultorDAO consultorDAO;

    @Mock
    private ServicioAuditoria servicioAuditoria;

    @InjectMocks
    private ServicioPregunta servicio;

    private Competencia gestionProyectos;
    private Factor alcance;

    @BeforeEach
    void setUp() {
        gestionProyectos = new Competencia();
        gestionProyectos.setId(1L);
        gestionProyectos.setNombre("GESTION DE PROYECTOS");

        alcance = new Factor();
        alcance.setId(10L);
        alcance.setNombre("GESTION DEL ALCANCE");
        alcance.setCompetencia(gestionProyectos);
    }

    private static OpcionPreguntaDTO opcion(int orden, int ponderacion, String texto) {
        return new OpcionPreguntaDTO(orden, ponderacion, texto);
    }

    private static List<OpcionPreguntaDTO> verdaderoFalso() {
        return List.of(opcion(1, 10, "Verdadero"), opcion(2, 0, "Falso"));
    }

    private AltaPreguntaDTO alta(String nombre, String texto, List<OpcionPreguntaDTO> opciones) {
        return new AltaPreguntaDTO(10L, nombre, texto, "  ", null, opciones);
    }

    private Pregunta preguntaGuardada(Long id, String... textosOpciones) {
        Pregunta p = new Pregunta();
        p.setId(id);
        p.setFactor(alcance);
        p.setNombre("WBS");
        p.setTexto("¿LA WBS FORMA PARTE DEL ALCANCE?");
        p.setTipo(TipoPregunta.OPCION_SIMPLE);
        p.setFechaModificacion(LocalDateTime.of(2026, 1, 1, 10, 0));
        for (int i = 0; i < textosOpciones.length; i++) {
            Opcion o = new Opcion();
            o.setId(100L + i);
            o.setPregunta(p);
            o.setOrdenVisualizacion(i + 1);
            o.setPonderacion(i == 0 ? 10 : 0);
            o.setTexto(textosOpciones[i]);
            p.getOpciones().add(o);
        }
        return p;
    }

    // ---------- CU 21: alta ----------

    @Test
    void altaGuardaLaPreguntaEnMayusculasConSusOpcionesOrdenadas() {
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));
        var opciones = List.of(opcion(2, 0, "falso"), opcion(1, 10, "verdadero"));

        PreguntaDetalleDTO resultado = servicio.darDeAltaPregunta(alta(" wbs ", "¿La WBS forma parte del alcance?", opciones));

        ArgumentCaptor<Pregunta> guardada = ArgumentCaptor.forClass(Pregunta.class);
        verify(preguntaDAO).save(guardada.capture());
        Pregunta p = guardada.getValue();
        assertThat(p.getNombre()).isEqualTo("WBS");
        assertThat(p.getTexto()).isEqualTo("¿LA WBS FORMA PARTE DEL ALCANCE?");
        assertThat(p.getDescripcion()).isNull();
        assertThat(p.getTipo()).isEqualTo(TipoPregunta.OPCION_SIMPLE);
        assertThat(p.getFactor()).isSameAs(alcance);
        assertThat(p.getFechaModificacion()).isNotNull();
        assertThat(p.getOpciones()).extracting(Opcion::getTexto).containsExactly("VERDADERO", "FALSO");
        assertThat(p.getOpciones()).allSatisfy(o -> assertThat(o.getPregunta()).isSameAs(p));
        assertThat(resultado.nombreCompetencia()).isEqualTo("GESTION DE PROYECTOS");
        assertThat(resultado.opciones()).hasSize(2);
    }

    @Test
    void altaRespetaElTipoYLaDescripcionCuandoVienen() {
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));
        var datos = new AltaPreguntaDTO(10L, "wbs", "texto", "una ayuda", TipoPregunta.OPCION_MULTIPLE, verdaderoFalso());

        PreguntaDetalleDTO resultado = servicio.darDeAltaPregunta(datos);

        assertThat(resultado.tipo()).isEqualTo(TipoPregunta.OPCION_MULTIPLE);
        assertThat(resultado.descripcion()).isEqualTo("UNA AYUDA");
    }

    @Test
    void altaRechazaNombreYTextoRepetidosEnElFactorInformandoAmbos() {
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));
        when(preguntaDAO.existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNull(10L, "WBS")).thenReturn(true);
        when(preguntaDAO.existsByFactorIdAndTextoIgnoreCaseAndFechaBajaIsNull(10L, "TEXTO")).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaPregunta(alta("wbs", "texto", verdaderoFalso())))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("nombre WBS")
                .hasMessageContaining("mismo texto")
                .hasMessageContaining("GESTION DEL ALCANCE")
                .extracting(e -> ((NegocioException) e).getCodigo())
                .isEqualTo("PREGUNTA_DUPLICADA");
        verify(preguntaDAO, never()).save(any());
    }

    @Test
    void altaRechazaSoloElTextoRepetido() {
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));
        when(preguntaDAO.existsByFactorIdAndTextoIgnoreCaseAndFechaBajaIsNull(10L, "TEXTO")).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaPregunta(alta("wbs", "texto", verdaderoFalso())))
                .isInstanceOf(NegocioException.class)
                .hasMessageNotContaining("nombre WBS")
                .hasMessageContaining("mismo texto");
    }

    @Test
    void altaRechazaPonderacionesQueNoSuman10() {
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));
        var opciones = List.of(opcion(1, 5, "Si"), opcion(2, 3, "No"));

        assertThatThrownBy(() -> servicio.darDeAltaPregunta(alta("wbs", "texto", opciones)))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("deben sumar 10 y suman 8")
                .extracting(e -> ((NegocioException) e).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        verify(preguntaDAO, never()).save(any());
    }

    @Test
    void altaRechazaPonderacionesNegativasAunqueSumen10() {
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));
        var opciones = List.of(opcion(1, 12, "Si"), opcion(2, -2, "No"));

        assertThatThrownBy(() -> servicio.darDeAltaPregunta(alta("wbs", "texto", opciones)))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("opción 2 no puede ser negativa")
                .hasMessageNotContaining("deben sumar");
    }

    @Test
    void altaRechazaMenosDeDosOpciones() {
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));

        assertThatThrownBy(() -> servicio.darDeAltaPregunta(alta("wbs", "texto", List.of(opcion(1, 10, "Unica")))))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("al menos 2 opciones");
    }

    @Test
    void altaRechazaOrdenYTextoDeOpcionRepetidos() {
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));
        var opciones = List.of(opcion(1, 5, "Si"), opcion(1, 5, "si"));

        assertThatThrownBy(() -> servicio.darDeAltaPregunta(alta("wbs", "texto", opciones)))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("El orden 1 está repetido")
                .hasMessageContaining("La opción SI está repetida")
                .extracting(e -> ((NegocioException) e).getCodigo())
                .isEqualTo("OPCIONES_INVALIDAS");
    }

    @Test
    void altaRechazaFactorDadoDeBaja() {
        alcance.setFechaBaja(LocalDate.now());
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));

        assertThatThrownBy(() -> servicio.darDeAltaPregunta(alta("wbs", "texto", verdaderoFalso())))
                .isInstanceOf(NegocioException.class)
                .extracting(e -> ((NegocioException) e).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void altaRechazaFactorDeUnaCompetenciaDadaDeBaja() {
        gestionProyectos.setFechaBaja(LocalDate.now());
        when(factorDAO.findById(10L)).thenReturn(Optional.of(alcance));

        assertThatThrownBy(() -> servicio.darDeAltaPregunta(alta("wbs", "texto", verdaderoFalso())))
                .isInstanceOf(NegocioException.class)
                .extracting(e -> ((NegocioException) e).getCodigo())
                .isEqualTo("FACTOR_INEXISTENTE");
    }

    // ---------- CU 20: búsqueda ----------

    @Test
    void buscarSinNingunCriterioInformaQueFaltaAlMenosUno() {
        assertThatThrownBy(() -> servicio.buscarPreguntas(null, null, "   "))
                .isInstanceOf(NegocioException.class)
                .extracting(e -> ((NegocioException) e).getCodigo())
                .isEqualTo("SIN_CRITERIOS");
        verify(preguntaDAO, never()).buscarFiltrado(any(), any(), anyString());
    }

    @Test
    void buscarPorNombreUsaContieneEnMayusculas() {
        when(preguntaDAO.buscarFiltrado(null, null, "WBS")).thenReturn(List.of(preguntaGuardada(5L, "SI", "NO")));

        List<PreguntaResumenDTO> resultado = servicio.buscarPreguntas(null, null, " wbs ");

        assertThat(resultado).singleElement().satisfies(r -> {
            assertThat(r.id()).isEqualTo(5L);
            assertThat(r.nombreCompetencia()).isEqualTo("GESTION DE PROYECTOS");
            assertThat(r.nombreFactor()).isEqualTo("GESTION DEL ALCANCE");
            assertThat(r.nombre()).isEqualTo("WBS");
        });
    }

    @Test
    void buscarSoloPorCompetenciaPasaNombreVacio() {
        when(preguntaDAO.buscarFiltrado(1L, null, "")).thenReturn(List.of());

        assertThat(servicio.buscarPreguntas(1L, null, null)).isEmpty();
        verify(preguntaDAO).buscarFiltrado(1L, null, "");
    }

    @Test
    void listarActivasDevuelveTodasLasPreguntasSinFiltrar() {
        when(preguntaDAO.findByFechaBajaIsNullOrderByNombreAsc()).thenReturn(List.of(preguntaGuardada(5L, "SI", "NO")));

        assertThat(servicio.listarActivas()).extracting(PreguntaResumenDTO::nombre).containsExactly("WBS");
    }

    @Test
    void obtenerPreguntaDevuelveSusOpciones() {
        when(preguntaDAO.buscarActivaPorId(5L)).thenReturn(Optional.of(preguntaGuardada(5L, "SI", "NO")));

        PreguntaDetalleDTO detalle = servicio.obtenerPreguntaPorId(5L);

        assertThat(detalle.idFactor()).isEqualTo(10L);
        assertThat(detalle.idCompetencia()).isEqualTo(1L);
        assertThat(detalle.opciones()).extracting(OpcionPreguntaDTO::texto).containsExactly("SI", "NO");
    }

    @Test
    void obtenerPreguntaInexistenteDevuelve404() {
        when(preguntaDAO.buscarActivaPorId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.obtenerPreguntaPorId(99L))
                .isInstanceOf(NegocioException.class)
                .extracting(e -> ((NegocioException) e).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ---------- CU 22: modificación ----------

    @Test
    void modificarActualizaDatosOpcionesYVersionSinCambiarElFactor() {
        Pregunta existente = preguntaGuardada(5L, "SI", "NO", "TAL VEZ");
        Opcion opcionSi = existente.getOpciones().get(0);
        when(preguntaDAO.buscarActivaPorId(5L)).thenReturn(Optional.of(existente));
        var datos = new ModificarPreguntaDTO("wbs nueva", "otro texto", "ayuda",
                List.of(opcion(1, 6, "si"), opcion(2, 4, "no")));

        PreguntaDetalleDTO resultado = servicio.modificarPregunta(5L, datos);

        assertThat(existente.getNombre()).isEqualTo("WBS NUEVA");
        assertThat(existente.getTexto()).isEqualTo("OTRO TEXTO");
        assertThat(existente.getDescripcion()).isEqualTo("AYUDA");
        assertThat(existente.getFactor()).isSameAs(alcance);
        assertThat(existente.getVersion()).isEqualTo(2);
        assertThat(existente.getFechaModificacion()).isAfter(LocalDateTime.of(2026, 1, 1, 10, 0));
        assertThat(existente.getOpciones()).extracting(Opcion::getPonderacion).containsExactly(6, 4);
        assertThat(existente.getOpciones().get(0)).isSameAs(opcionSi); // se actualiza, no se recrea
        assertThat(resultado.opciones()).hasSize(2);
        verify(preguntaDAO).existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNullAndIdNot(10L, "WBS NUEVA", 5L);
        verify(preguntaDAO).save(existente);
    }

    @Test
    void modificarAgregaOpcionesNuevas() {
        Pregunta existente = preguntaGuardada(5L, "SI", "NO");
        when(preguntaDAO.buscarActivaPorId(5L)).thenReturn(Optional.of(existente));
        var datos = new ModificarPreguntaDTO("wbs", "texto", null,
                List.of(opcion(3, 2, "a veces"), opcion(1, 5, "si"), opcion(2, 3, "no")));

        servicio.modificarPregunta(5L, datos);

        assertThat(existente.getOpciones()).extracting(Opcion::getTexto).containsExactly("SI", "NO", "A VECES");
        assertThat(existente.getOpciones().get(2).getId()).isNull();
        assertThat(existente.getDescripcion()).isNull();
    }

    @Test
    void modificarNoPermiteQuitarUnaOpcionYaUsadaEnCuestionarios() {
        Pregunta existente = preguntaGuardada(5L, "SI", "NO", "TAL VEZ");
        when(preguntaDAO.buscarActivaPorId(5L)).thenReturn(Optional.of(existente));
        when(preguntaDAO.opcionUsadaEnCuestionarios(102L)).thenReturn(true);
        var datos = new ModificarPreguntaDTO("wbs", "texto", null, List.of(opcion(1, 10, "si"), opcion(2, 0, "no")));

        assertThatThrownBy(() -> servicio.modificarPregunta(5L, datos))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("TAL VEZ")
                .extracting(e -> ((NegocioException) e).getCodigo())
                .isEqualTo("OPCION_EN_USO");
        verify(preguntaDAO, never()).save(any());
    }

    @Test
    void modificarRechazaNombreRepetidoEnOtraPreguntaDelFactor() {
        when(preguntaDAO.buscarActivaPorId(5L)).thenReturn(Optional.of(preguntaGuardada(5L, "SI", "NO")));
        when(preguntaDAO.existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNullAndIdNot(10L, "OTRA", 5L)).thenReturn(true);
        var datos = new ModificarPreguntaDTO("otra", "texto", null, verdaderoFalso());

        assertThatThrownBy(() -> servicio.modificarPregunta(5L, datos))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("nombre OTRA");
        verify(preguntaDAO, never()).save(any());
    }

    @Test
    void modificarValidaPonderacionesAntesDeTocarLaPregunta() {
        Pregunta existente = preguntaGuardada(5L, "SI", "NO");
        when(preguntaDAO.buscarActivaPorId(5L)).thenReturn(Optional.of(existente));
        var datos = new ModificarPreguntaDTO("otra", "texto", null, List.of(opcion(1, 1, "si"), opcion(2, 1, "no")));

        assertThatThrownBy(() -> servicio.modificarPregunta(5L, datos)).isInstanceOf(NegocioException.class);
        assertThat(existente.getNombre()).isEqualTo("WBS");
    }

    // ---------- CU 23: baja ----------

    @Test
    void bajaEsLogicaYRegistraAuditoriaConElConsultor() {
        Pregunta existente = preguntaGuardada(5L, "SI", "NO");
        Consultor consultor = new Consultor();
        consultor.setNombreUsuario("consultor");
        when(preguntaDAO.buscarActivaPorId(5L)).thenReturn(Optional.of(existente));
        when(consultorDAO.findByNombreUsuario("consultor")).thenReturn(Optional.of(consultor));

        servicio.darDeBajaPregunta(5L, "consultor");

        assertThat(existente.getFechaBaja()).isEqualTo(LocalDate.now());
        verify(preguntaDAO).save(existente);
        verify(preguntaDAO, never()).delete(any());
        verify(servicioAuditoria).registrarBaja(existente, consultor);
    }

    @Test
    void bajaDePreguntaInexistenteNoAudita() {
        when(preguntaDAO.buscarActivaPorId(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.darDeBajaPregunta(7L, "consultor"))
                .isInstanceOf(NegocioException.class)
                .extracting(e -> ((NegocioException) e).getCodigo())
                .isEqualTo("PREGUNTA_INEXISTENTE");
        verify(servicioAuditoria, never()).registrarBaja(any(), any());
    }

    @Test
    void bajaConConsultorDesconocidoNoModificaLaPregunta() {
        Pregunta existente = preguntaGuardada(5L, "SI", "NO");
        when(preguntaDAO.buscarActivaPorId(5L)).thenReturn(Optional.of(existente));
        when(consultorDAO.findByNombreUsuario(eq("fantasma"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.darDeBajaPregunta(5L, "fantasma"))
                .isInstanceOf(NegocioException.class)
                .extracting(e -> ((NegocioException) e).getStatus())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(existente.getFechaBaja()).isNull();
        verify(servicioAuditoria, never()).registrarBaja(any(), any());
    }
}
