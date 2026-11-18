package com.capitalhumano.cuestionario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.pregunta.Opcion;

@Entity
@Table(name = "item_opcion")
@Getter
@Setter
@NoArgsConstructor
public class ItemOpcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item_pregunta")
    private ItemPregunta itemPregunta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_opcion")
    private Opcion opcion;

    @Column(nullable = false)
    private Boolean respondido = false;
}
