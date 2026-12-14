package com.capitalhumano.evaluacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.auth.Consultor;
import com.capitalhumano.cuestionario.Cuestionario;
import com.capitalhumano.puesto.Puesto;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "evaluacion")
@Getter
@Setter
@NoArgsConstructor
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_puesto")
    private Puesto puesto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_consultor")
    private Consultor consultor;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion;

    @Column(name = "fecha_cierre")
    private LocalDate fechaCierre;

    @Column(name = "duracion_en_minutos", nullable = false)
    private Integer duracionEnMinutos;

    @Column(name = "cant_preguntas_por_bloque", nullable = false)
    private Integer cantPreguntasPorBloque;

    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Cuestionario> cuestionarios = new ArrayList<>();
}
