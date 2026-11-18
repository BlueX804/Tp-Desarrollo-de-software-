package com.capitalhumano.cuestionario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.catalogo.Factor;

@Entity
@Table(name = "puntaje_factor")
@Getter
@Setter
@NoArgsConstructor
public class PuntajeFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_puntaje_competencia")
    private PuntajeCompetencia puntajeCompetencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_factor")
    private Factor factor;

    @Column(nullable = false)
    private Double puntaje;
}
