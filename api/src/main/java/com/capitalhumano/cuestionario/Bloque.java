package com.capitalhumano.cuestionario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bloque")
@Getter
@Setter
@NoArgsConstructor
public class Bloque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cuestionario")
    private Cuestionario cuestionario;

    @Column(name = "nro_bloque", nullable = false)
    private Integer nroBloque;

    @OneToMany(mappedBy = "bloque", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordenVisualizacion")
    private List<ItemPregunta> itemsPregunta = new ArrayList<>();
}
