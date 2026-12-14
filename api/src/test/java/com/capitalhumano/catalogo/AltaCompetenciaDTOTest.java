package com.capitalhumano.catalogo;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.jspecify.annotations.NonNull;

/** Flujo alternativo 2.A: si faltan datos se informan TODAS las omisiones juntas. */
class AltaCompetenciaDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void sinDatosInformaTodasLasOmisiones() {
        var errores = validator.validate(new AltaCompetenciaDTO(" ", "", null, null));

        assertThat(errores).extracting((@NonNull ConstraintViolation<AltaCompetenciaDTO> error) -> error.getMessage())
                .containsExactlyInAnyOrder(
                "El código es obligatorio",
                "El nombre es obligatorio",
                "La descripción es obligatoria",
                "El tipo es obligatorio");
    }

    @Test
    void codigoMasLargoQueLaColumnaEsInvalido() {
        var errores = validator.validate(
                new AltaCompetenciaDTO("X".repeat(21), "LIDERAZGO", "DESC", TipoCompetencia.TECNICA));

        assertThat(errores).extracting((@NonNull ConstraintViolation<AltaCompetenciaDTO> error) -> error.getMessage())
                .containsExactly("El código admite como máximo 20 caracteres");
    }

    @Test
    void datosCompletosSonValidos() {
        var errores = validator.validate(
                new AltaCompetenciaDTO("LID", "LIDERAZGO", "DESC", TipoCompetencia.ACTITUDINAL));

        assertThat(errores).isEmpty();
    }
}
