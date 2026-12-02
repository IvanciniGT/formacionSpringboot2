package com.curso.diccionarios.impl.bbdd.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** La fila de un significado en la tabla «significados». */
@Data
@Entity
@Table(name = "significados")
public class Significado {

    static final int LONGITUD_DEL_TEXTO = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // El significado más largo de los diccionarios de hoy tiene 105 caracteres: con 100 no cabría.
    // 255 deja sitio para el doble largo y es el tamaño de texto «normal» en casi cualquier base de datos.
    @Column(name = "texto", length = LONGITUD_DEL_TEXTO, nullable = false)
    private String texto;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "palabra_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Palabra palabra;

}
