package com.capitalhumano.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.capitalhumano.common.NegocioException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;

/** Tests unitarios: el DAO es un mock, así que no hace falta la base de datos. */
@ExtendWith(MockitoExtension.class)
class ServicioCompetenciaTest {

    @Mock
    private CompetenciaDAO competenciaDAO;

    @InjectMocks
    private ServicioCompetencia servicio;

    private AltaCompetenciaDTO datos(String codigo, String nombre) {
        return new AltaCompetenciaDTO(codigo, nombre, "capacidad de guiar equipos", TipoCompetencia.ACTITUDINAL);
    }

    @Test
    void altaGuardaLaCompetenciaEnMayusculasYSinEspaciosSobrantes() {
        CompetenciaResumenDTO resultado = servicio.darDeAltaCompetencia(datos("  lid ", "Liderazgo"));

        ArgumentCaptor<Competencia> guardada = ArgumentCaptor.forClass(Competencia.class);
        verify(competenciaDAO).save(guardada.capture());
        assertThat(guardada.getValue().getCodigo()).isEqualTo("LID");
        assertThat(guardada.getValue().getNombre()).isEqualTo("LIDERAZGO");
        assertThat(guardada.getValue().getDescripcion()).isEqualTo("CAPACIDAD DE GUIAR EQUIPOS");
        assertThat(guardada.getValue().getTipo()).isEqualTo(TipoCompetencia.ACTITUDINAL);
        assertThat(guardada.getValue().getFechaBaja()).isNull();
        assertThat(resultado.nombre()).isEqualTo("LIDERAZGO");
    }

    @Test
    void altaConCodigoExistenteLanzaConflictoYNoGuarda() {
        when(competenciaDAO.existsByCodigoIgnoreCase("LID")).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaCompetencia(datos("lid", "Liderazgo")))
                .isInstanceOf(NegocioException.class)
                .hasMessage("Ya existe una competencia con el código LID")
                .satisfies(e -> {
                    assertThat(((NegocioException) e).getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(((NegocioException) e).getCodigo()).isEqualTo("COMPETENCIA_DUPLICADA");
                });
        verify(competenciaDAO, never()).save(any());
    }

    @Test
    void altaConNombreExistenteLanzaConflicto() {
        when(competenciaDAO.existsByNombreIgnoreCaseAndFechaBajaIsNull("LIDERAZGO")).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaCompetencia(datos("LID", "liderazgo")))
                .isInstanceOf(NegocioException.class)
                .hasMessage("Ya existe una competencia con el nombre LIDERAZGO");
        verify(competenciaDAO, never()).save(any());
    }

    @Test
    void altaConCodigoYNombreExistentesInformaAmbos() {
        when(competenciaDAO.existsByCodigoIgnoreCase("LID")).thenReturn(true);
        when(competenciaDAO.existsByNombreIgnoreCaseAndFechaBajaIsNull("LIDERAZGO")).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaCompetencia(datos("LID", "LIDERAZGO")))
                .hasMessage("Ya existe una competencia con el código LID y con el nombre LIDERAZGO");
    }

    @Test
    void listarSinNombreBuscaTodasLasActivas() {
        Competencia c = new Competencia();
        c.setCodigo("LID");
        c.setNombre("LIDERAZGO");
        when(competenciaDAO.findByNombreContainingIgnoreCaseAndFechaBajaIsNullOrderByNombreAsc(""))
                .thenReturn(List.of(c));

        List<CompetenciaResumenDTO> resultado = servicio.listarCompetencias(null);

        assertThat(resultado)
                .extracting((@NonNull CompetenciaResumenDTO competencia) -> competencia.codigo())
                .containsExactly("LID");
    }
}
