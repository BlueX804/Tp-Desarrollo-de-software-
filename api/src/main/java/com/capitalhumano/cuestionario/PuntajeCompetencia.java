package com.capitalhumano.cuestionario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.catalogo.Competencia;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "puntaje_competencia")
@Getter
@Setter
@NoArgsConstructor
public class PuntajeCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cuestionario")
    private Cuestionario cuestionario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competencia")
    private Competencia competencia;

    @Column(nullable = false)
    private Double puntaje;

    @OneToMany(mappedBy = "puntajeCompetencia", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PuntajeFactor> puntajesFactor = new ArrayList<>();
}
