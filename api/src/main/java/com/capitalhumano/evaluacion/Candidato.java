package com.capitalhumano.evaluacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.common.Genero;
import com.capitalhumano.common.TipoDocumento;
import java.time.LocalDate;

@Entity
@Table(name = "candidato")
@Getter
@Setter
@NoArgsConstructor
public class Candidato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nro_candidato", nullable = false, unique = true)
    private Long nroCandidato;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false, length = 5)
    private TipoDocumento tipoDocumento;

    @Column(name = "nro_documento", nullable = false, length = 20)
    private String nroDocumento;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Enumerated(EnumType.STRING)
    private Genero genero;

    @Column(length = 150)
    private String email;

    @Column(length = 100)
    private String escolaridad;

    @Column(length = 100)
    private String nacionalidad;
}
