package com.capitalhumano.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.capitalhumano.common.NegocioException;
import java.time.LocalDate;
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
class ServicioFactorTest {

    @Mock
    private FactorDAO factorDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    @InjectMocks
    private ServicioFactor servicio;

    private Competencia liderazgo;

    @BeforeEach
    void setUp() {
        liderazgo = new Competencia();
        liderazgo.setId(1L);
        liderazgo.setCodigo("LID");
        liderazgo.setNombre("LIDERAZGO");
    }

    private AltaFactorDTO datos(String codigo, String nombre, int nroOrden) {
        return new AltaFactorDTO(codigo, nombre, "descripcion del factor", 1L, nroOrden);
    }

    private Factor factorConOrden(int nroOrden) {
        Factor f = new Factor();
        f.setCompetencia(liderazgo);
        f.setNroOrden(nroOrden);
        return f;
    }

    @Test
    void altaGuardaElFactorEnMayusculasAsociadoASuCompetencia() {
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(liderazgo));

        FactorResumenDTO resultado = servicio.darDeAltaFactor(datos(" lid01 ", "Toma de decisiones", 1));

        ArgumentCaptor<Factor> guardado = ArgumentCaptor.forClass(Factor.class);
        verify(factorDAO).save(guardado.capture());
        assertThat(guardado.getValue().getCodigo()).isEqualTo("LID01");
        assertThat(guardado.getValue().getNombre()).isEqualTo("TOMA DE DECISIONES");
        assertThat(guardado.getValue().getDescripcion()).isEqualTo("DESCRIPCION DEL FACTOR");
        assertThat(guardado.getValue().getNroOrden()).isEqualTo(1);
        assertThat(guardado.getValue().getCompetencia()).isSameAs(liderazgo);
        assertThat(resultado.nombreCompetencia()).isEqualTo("LIDERAZGO");
    }

    @Test
    void altaConCodigoExistenteLanzaConflictoYNoGuarda() {
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(liderazgo));
        when(factorDAO.existsByCodigoIgnoreCase("LID01")).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaFactor(datos("lid01", "TOMA DE DECISIONES", 1)))
                .isInstanceOf(NegocioException.class)
                .hasMessage("Ya existe un factor con el código LID01")
                .satisfies(e -> assertThat(((NegocioException) e).getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(factorDAO, never()).save(any());
    }

    @Test
    void altaConNombreExistenteEnLaCompetenciaLanzaConflicto() {
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(liderazgo));
        when(factorDAO.existsByCompetenciaIdAndNombreIgnoreCaseAndFechaBajaIsNull(1L, "TOMA DE DECISIONES"))
                .thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaFactor(datos("LID01", "toma de decisiones", 1)))
                .hasMessage("Ya existe un factor con el nombre TOMA DE DECISIONES en la competencia LIDERAZGO");
        verify(factorDAO, never()).save(any());
    }

    @Test
    void altaConNroDeOrdenOcupadoLanzaConflicto() {
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(liderazgo));
        when(factorDAO.existsByCompetenciaIdAndNroOrden(1L, 2)).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaFactor(datos("LID02", "DELEGACION", 2)))
                .hasMessage("El nro de orden 2 ya existe para la competencia LIDERAZGO");
        verify(factorDAO, never()).save(any());
    }

    @Test
    void altaConVariosConflictosLosInformaTodos() {
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(liderazgo));
        when(factorDAO.existsByCodigoIgnoreCase("LID01")).thenReturn(true);
        when(factorDAO.existsByCompetenciaIdAndNroOrden(1L, 1)).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaFactor(datos("LID01", "OTRO", 1)))
                .hasMessage("Ya existe un factor con el código LID01. "
                        + "El nro de orden 1 ya existe para la competencia LIDERAZGO");
    }

    @Test
    void altaConCompetenciaDadaDeBajaLanzaNoEncontrado() {
        liderazgo.setFechaBaja(LocalDate.now());
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(liderazgo));

        assertThatThrownBy(() -> servicio.darDeAltaFactor(datos("LID01", "X", 1)))
                .isInstanceOf(NegocioException.class)
                .satisfies(e -> {
                    assertThat(((NegocioException) e).getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(((NegocioException) e).getCodigo()).isEqualTo("COMPETENCIA_INEXISTENTE");
                });
        verify(factorDAO, never()).save(any());
    }

    @Test
    void ordenesDisponiblesIncluyeHuecosYElSiguienteAlUltimo() {
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(liderazgo));
        when(factorDAO.findByCompetenciaIdOrderByNroOrdenAsc(1L))
                .thenReturn(List.of(factorConOrden(1), factorConOrden(3), factorConOrden(4)));

        assertThat(servicio.ordenesDisponibles(1L)).containsExactly(2, 5);
    }

    @Test
    void ordenesDisponiblesDeCompetenciaSinFactoresEsUno() {
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(liderazgo));
        when(factorDAO.findByCompetenciaIdOrderByNroOrdenAsc(1L)).thenReturn(List.of());

        assertThat(servicio.ordenesDisponibles(1L)).containsExactly(1);
    }
}
