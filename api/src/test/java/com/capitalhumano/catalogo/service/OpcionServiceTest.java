package com.capitalhumano.catalogo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

import com.capitalhumano.catalogo.Opcion;
import com.capitalhumano.catalogo.dao.OpcionDao;
import com.capitalhumano.catalogo.dto.AltaOpcionRequest;
import com.capitalhumano.catalogo.exception.OrdenOpcionDuplicadoException;
import com.capitalhumano.catalogo.exception.PreguntaNoDisponibleException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class OpcionServiceTest {
    private static final Long ID_PREGUNTA = 15L;

    @Mock
    private OpcionDao opcionDao;

    @InjectMocks
    private OpcionService opcionService;

    @Captor
    private ArgumentCaptor<Opcion> opcionCaptor;

    @Test
    void listaOpcionesOrdenadasPorElDao() {
        when(opcionDao.existePreguntaActiva(ID_PREGUNTA)).thenReturn(true);
        when(opcionDao.buscarPorPregunta(ID_PREGUNTA)).thenReturn(List.of(
                new Opcion(ID_PREGUNTA, 1, 10, "Siempre"),
                new Opcion(ID_PREGUNTA, 2, 5, "A veces")));

        var opciones = opcionService.listar(ID_PREGUNTA);

        assertThat(opciones).hasSize(2);
        assertThat(opciones).extracting("ordenVisualizacion").containsExactly(1, 2);
        verify(opcionDao).buscarPorPregunta(ID_PREGUNTA);
    }

    @Test
    void creaOpcionValida() {
        when(opcionDao.existePreguntaActiva(ID_PREGUNTA)).thenReturn(true);
        when(opcionDao.existeOrdenVisualizacion(ID_PREGUNTA, 3)).thenReturn(false);
        when(opcionDao.buscarPorPregunta(ID_PREGUNTA)).thenReturn(List.of(
                new Opcion(ID_PREGUNTA, 1, 1, "Nunca"),
                new Opcion(ID_PREGUNTA, 2, 2, "A veces")));
        when(opcionDao.guardar(any(Opcion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        var respuesta = opcionService.crear(ID_PREGUNTA, new AltaOpcionRequest(3, 7, "  Frecuentemente  "));

        assertThat(respuesta.idPregunta()).isEqualTo(ID_PREGUNTA);
        assertThat(respuesta.ordenVisualizacion()).isEqualTo(3);
        assertThat(respuesta.ponderacion()).isEqualTo(7);
        assertThat(respuesta.texto()).isEqualTo("Frecuentemente");
        verify(opcionDao).guardar(opcionCaptor.capture());
        assertThat(opcionCaptor.getValue().getTexto()).isEqualTo("Frecuentemente");
    }

    @Test
    void rechazaOrdenYaUtilizado() {
        when(opcionDao.existePreguntaActiva(ID_PREGUNTA)).thenReturn(true);
        when(opcionDao.existeOrdenVisualizacion(ID_PREGUNTA, 1)).thenReturn(true);

        assertThatThrownBy(() -> opcionService.crear(ID_PREGUNTA,
                new AltaOpcionRequest(1, 10, "Siempre")))
                .isInstanceOf(OrdenOpcionDuplicadoException.class);

        verify(opcionDao, never()).guardar(any(Opcion.class));
    }

    @Test
    void rechazaPreguntaInexistenteODadaDeBaja() {
        when(opcionDao.existePreguntaActiva(ID_PREGUNTA)).thenReturn(false);

        assertThatThrownBy(() -> opcionService.listar(ID_PREGUNTA))
                .isInstanceOf(PreguntaNoDisponibleException.class);

        verify(opcionDao, never()).buscarPorPregunta(ID_PREGUNTA);
    }

    @Test
    void rechazaPonderacionQueSuperaDiezPuntos() {
        when(opcionDao.existePreguntaActiva(ID_PREGUNTA)).thenReturn(true);
        when(opcionDao.buscarPorPregunta(ID_PREGUNTA)).thenReturn(List.of(
                new Opcion(ID_PREGUNTA, 1, 6, "Nunca"),
                new Opcion(ID_PREGUNTA, 2, 3, "A veces")));

        assertThatThrownBy(() -> opcionService.crear(ID_PREGUNTA,
                new AltaOpcionRequest(3, 2, "Siempre")))
                .isInstanceOf(com.capitalhumano.common.NegocioException.class)
                .hasMessageContaining("ponderación 0")
                .hasMessageContaining("Puntos disponibles: 1");

        verify(opcionDao, never()).guardar(any(Opcion.class));
    }

    @Test
    void buscaOpcionesEnLotesDeCinco() {
        when(opcionDao.buscarPorTexto(eq("siempre"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(
                        new Opcion(ID_PREGUNTA, 1, 10, "Siempre"))));

        var resultado = opcionService.buscar("siempre", 0);

        assertThat(resultado.getContent()).hasSize(1);
    }

    @Test
    void convierteConflictoDeUnicidadDeBaseEn409() {
        when(opcionDao.existePreguntaActiva(ID_PREGUNTA)).thenReturn(true);
        when(opcionDao.existeOrdenVisualizacion(ID_PREGUNTA, 2)).thenReturn(false);
        when(opcionDao.buscarPorPregunta(ID_PREGUNTA)).thenReturn(List.of(
                new Opcion(ID_PREGUNTA, 1, 6, "Nunca")));
        when(opcionDao.guardar(any(Opcion.class)))
                .thenThrow(new DataIntegrityViolationException("orden duplicado por concurrencia"));

        assertThatThrownBy(() -> opcionService.crear(ID_PREGUNTA,
                new AltaOpcionRequest(2, 4, "A veces")))
                .isInstanceOf(OrdenOpcionDuplicadoException.class);
    }

    @Test
    void modificaUnaOpcionSinCambiarLaSumaFinal() {
        Opcion opcion = new Opcion(ID_PREGUNTA, 2, 3, "A veces");
        java.lang.reflect.Field idField = null;
        try {
            idField = Opcion.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(opcion, 20L);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError(ex);
        }
        Opcion otra = new Opcion(ID_PREGUNTA, 1, 7, "Nunca");
        try {
            idField = Opcion.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(otra, 21L);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError(ex);
        }
        when(opcionDao.existePreguntaActiva(ID_PREGUNTA)).thenReturn(true);
        when(opcionDao.buscarPorId(20L)).thenReturn(opcion);
        when(opcionDao.buscarPorPregunta(ID_PREGUNTA)).thenReturn(List.of(
                otra,
                opcion));
        when(opcionDao.guardar(any(Opcion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        var respuesta = opcionService.modificar(ID_PREGUNTA, 20L,
                new AltaOpcionRequest(2, 3, "Casi siempre"));

        assertThat(respuesta.texto()).isEqualTo("Casi siempre");
        verify(opcionDao).guardar(opcion);
    }

    @Test
    void rechazaBajaSiQuedariaUnaSumaIncompleta() {
        Opcion opcion = new Opcion(ID_PREGUNTA, 1, 6, "Nunca");
        java.lang.reflect.Field idField = null;
        try {
            idField = Opcion.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(opcion, 20L);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError(ex);
        }
        Opcion restante = new Opcion(ID_PREGUNTA, 2, 3, "A veces");
        try {
            java.lang.reflect.Field restanteId = Opcion.class.getDeclaredField("id");
            restanteId.setAccessible(true);
            restanteId.set(restante, 21L);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError(ex);
        }
        when(opcionDao.existePreguntaActiva(ID_PREGUNTA)).thenReturn(true);
        when(opcionDao.buscarPorId(20L)).thenReturn(opcion);
        when(opcionDao.buscarPorPregunta(ID_PREGUNTA)).thenReturn(List.of(opcion, restante));

        assertThatThrownBy(() -> opcionService.eliminar(ID_PREGUNTA, 20L))
                .isInstanceOf(com.capitalhumano.common.NegocioException.class)
                .hasMessageContaining("suma sería 3/10");

        verify(opcionDao, never()).eliminar(20L);
    }
}
