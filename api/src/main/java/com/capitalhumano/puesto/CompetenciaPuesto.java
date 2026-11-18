package com.capitalhumano.puesto;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.catalogo.Competencia;

@Entity
@Table(name = "competencia_puesto")
@Getter
@Setter
@NoArgsConstructor
public class CompetenciaPuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_puesto")
    private Puesto puesto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competencia")
    private Competencia competencia;

    @Column(name = "ponderacion_requerida", nullable = false)
    private Integer ponderacionRequerida;
}
