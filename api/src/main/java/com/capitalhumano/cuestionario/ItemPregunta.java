package com.capitalhumano.cuestionario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.pregunta.Pregunta;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "item_pregunta")
@Getter
@Setter
@NoArgsConstructor
public class ItemPregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_bloque")
    private Bloque bloque;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pregunta")
    private Pregunta pregunta;

    @Column(name = "orden_visualizacion", nullable = false)
    private Integer ordenVisualizacion;

    @Column(name = "puntaje_obtenido")
    private Double puntajeObtenido;

    @OneToMany(mappedBy = "itemPregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemOpcion> itemsOpcion = new ArrayList<>();
}
