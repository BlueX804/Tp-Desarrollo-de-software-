package com.capitalhumano.pregunta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.catalogo.FactorDAO;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServicioPreguntaTest {
    @Mock private PreguntaRepository preguntaRepository;
    @Mock private FactorDAO factorDAO;
    @InjectMocks private ServicioPregunta servicio;

    @Test
    void creaPreguntaValida() {
        Factor factor = new Factor();
        factor.setId(1L);
        when(factorDAO.findById(1L)).thenReturn(Optional.of(factor));

        Pregunta guardada = new Pregunta();
        guardada.setId(10L);
        guardada.setFactor(factor);
        guardada.setNombre("Pregunta ejemplo");
        guardada.setTexto("¿Texto?");
        guardada.setTipo(TipoPregunta.OPCION_SIMPLE);
        when(preguntaRepository.save(any(Pregunta.class))).thenReturn(guardada);

        PreguntaResumenDTO respuesta = servicio.crear(new AltaPreguntaDTO(
                1L, "Pregunta ejemplo", "¿Texto?", "Descripción", TipoPregunta.OPCION_SIMPLE, 1));

        assertThat(respuesta.id()).isEqualTo(10L);
        assertThat(respuesta.nombre()).isEqualTo("Pregunta ejemplo");
        verify(preguntaRepository).save(any(Pregunta.class));
    }
}
