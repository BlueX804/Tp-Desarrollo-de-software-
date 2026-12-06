package com.capitalhumano.puesto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.capitalhumano.catalogo.Competencia;
import com.capitalhumano.catalogo.CompetenciaDAO;
import com.capitalhumano.common.NegocioException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class ServicioPuestoTest {

    @Mock
    private PuestoDAO puestoDAO;

    @Mock
    private EmpresaDAO empresaDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    @InjectMocks
    private ServicioPuesto servicio;

    private Empresa acme;
    private Competencia liderazgo;
    private Competencia programacion;

    @BeforeEach
    void setUp() {
        acme = new Empresa();
        acme.setId(10L);
        acme.setNombre("ACME SA");
        liderazgo = competencia(1L, "LID", "LIDERAZGO");
        programacion = competencia(2L, "PRG", "PROGRAMACION");
        lenient().when(empresaDAO.findById(10L)).thenReturn(Optional.of(acme));
    }

    private static Competencia competencia(Long id, String codigo, String nombre) {
        Competencia c = new Competencia();
        c.setId(id);
        c.setCodigo(codigo);
        c.setNombre(nombre);
        return c;
    }

    private static AltaPuestoDTO datos(List<CompetenciaPuestoDTO> caracteristicas) {
        return new AltaPuestoDTO(" dev01 ", "Desarrollador java", "desarrolla sistemas", 10L, caracteristicas);
    }

    private static CompetenciaPuestoDTO cp(long idCompetencia, Integer ponderacion) {
        return new CompetenciaPuestoDTO(idCompetencia, ponderacion);
    }

    @Test
    void altaGuardaElPuestoConSusCaracteristicasEnMayusculas() {
        when(competenciaDAO.findAllById(Set.of(1L, 2L))).thenReturn(List.of(liderazgo, programacion));

        PuestoDetalleDTO resultado = servicio.darDeAltaPuesto(datos(List.of(cp(1, 7), cp(2, 10))));

        ArgumentCaptor<Puesto> guardado = ArgumentCaptor.forClass(Puesto.class);
        verify(puestoDAO).save(guardado.capture());
        Puesto p = guardado.getValue();
        assertThat(p.getCodigo()).isEqualTo("DEV01");
        assertThat(p.getNombre()).isEqualTo("DESARROLLADOR JAVA");
        assertThat(p.getDescripcion()).isEqualTo("DESARROLLA SISTEMAS");
        assertThat(p.getEmpresa()).isSameAs(acme);
        assertThat(p.getCompetencias()).hasSize(2);
        assertThat(p.getCompetencias()).allSatisfy(cp -> assertThat(cp.getPuesto()).isSameAs(p));
        assertThat(resultado.caracteristicas())
                .extracting(PuestoDetalleDTO.Caracteristica::nombreCompetencia,
                        PuestoDetalleDTO.Caracteristica::ponderacionRequerida)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("LIDERAZGO", 7),
                        org.assertj.core.groups.Tuple.tuple("PROGRAMACION", 10));
        assertThat(resultado.nombreEmpresa()).isEqualTo("ACME SA");
    }

    @Test
    void ponderacionCeroEsValida() {
        when(competenciaDAO.findAllById(Set.of(1L))).thenReturn(List.of(liderazgo));

        servicio.darDeAltaPuesto(datos(List.of(cp(1, 0))));

        verify(puestoDAO).save(any());
    }

    @Test
    void altaConCodigoYNombreExistentesLanzaConflicto() {
        when(puestoDAO.existsByCodigoIgnoreCaseAndFechaBajaIsNull("DEV01")).thenReturn(true);
        when(puestoDAO.existsByNombreIgnoreCaseAndFechaBajaIsNull("DESARROLLADOR JAVA")).thenReturn(true);

        assertThatThrownBy(() -> servicio.darDeAltaPuesto(datos(List.of(cp(1, 5)))))
                .isInstanceOf(NegocioException.class)
                .hasMessage("Ya existe un puesto con el código DEV01 y con el nombre DESARROLLADOR JAVA")
                .satisfies(e -> assertThat(((NegocioException) e).getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void altaSinCompetenciasEsInvalida() {
        assertThatThrownBy(() -> servicio.darDeAltaPuesto(datos(List.of())))
                .hasMessage("El puesto debe tener al menos una competencia");
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void competenciaRepetidaEsInvalida() {
        assertThatThrownBy(() -> servicio.darDeAltaPuesto(datos(List.of(cp(1, 5), cp(1, 8)))))
                .hasMessage("Cada competencia puede estar una sola vez en el puesto");
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void ponderacionFueraDeRangoEsInvalida() {
        assertThatThrownBy(() -> servicio.darDeAltaPuesto(datos(List.of(cp(1, 11)))))
                .hasMessage("Todas las competencias deben estar ponderadas con un valor entre 0 y 10");
        assertThatThrownBy(() -> servicio.darDeAltaPuesto(datos(List.of(cp(1, -1)))))
                .hasMessage("Todas las competencias deben estar ponderadas con un valor entre 0 y 10");
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void competenciaDadaDeBajaNoSePuedeUsar() {
        programacion.setFechaBaja(LocalDate.now());
        when(competenciaDAO.findAllById(Set.of(1L, 2L))).thenReturn(List.of(liderazgo, programacion));

        assertThatThrownBy(() -> servicio.darDeAltaPuesto(datos(List.of(cp(1, 5), cp(2, 5)))))
                .isInstanceOf(NegocioException.class)
                .satisfies(e -> assertThat(((NegocioException) e).getCodigo()).isEqualTo("COMPETENCIA_INEXISTENTE"));
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void empresaInexistenteLanzaNoEncontrado() {
        when(empresaDAO.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.darDeAltaPuesto(datos(List.of(cp(1, 5)))))
                .isInstanceOf(NegocioException.class)
                .satisfies(e -> {
                    assertThat(((NegocioException) e).getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(((NegocioException) e).getCodigo()).isEqualTo("EMPRESA_INEXISTENTE");
                });
    }
}
