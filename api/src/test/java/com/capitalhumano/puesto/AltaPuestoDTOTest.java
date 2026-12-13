package com.capitalhumano.puesto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Flujo alternativo 2.A del CU 09: se informan TODAS las omisiones juntas. */
class AltaPuestoDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void sinDatosInformaTodasLasOmisiones() {
        var errores = validator.validate(new AltaPuestoDTO("", " ", null, null, List.of()));

        assertThat(errores).extracting(ConstraintViolation::getMessage).containsExactlyInAnyOrder(
                "El código es obligatorio",
                "El nombre es obligatorio",
                "La descripción es obligatoria",
                "La empresa es obligatoria",
                "El puesto debe tener al menos una competencia");
    }

    @Test
    void validaLaPonderacionDeCadaCompetenciaDeLaLista() {
        var errores = validator.validate(new AltaPuestoDTO("DEV", "DEV", "DESC", 1L,
                List.of(new CompetenciaPuestoDTO(1L, 15), new CompetenciaPuestoDTO(2L, null))));

        assertThat(errores).hasSize(2).allSatisfy(e -> assertThat(e.getMessage())
                .isEqualTo("Todas las competencias deben estar ponderadas con un valor entre 0 y 10"));
    }
}
