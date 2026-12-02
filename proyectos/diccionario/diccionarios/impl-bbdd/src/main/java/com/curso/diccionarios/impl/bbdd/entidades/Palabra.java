package com.curso.diccionarios.impl.bbdd.entidades;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * La fila de una palabra en la tabla «palabras», con sus significados.
 *
 * Una misma palabra puede estar en varios diccionarios («pie» en español y en inglés),
 * pero solo una vez en cada uno: de eso se encarga la restricción de unicidad.
 */
@Data
@Entity
@Table(name = "palabras", uniqueConstraints = @UniqueConstraint(columnNames = { "diccionario_id", "texto" }))
public class Palabra {

    static final int LONGITUD_DEL_TEXTO = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // La palabra más larga de los diccionarios de hoy tiene 16 letras (en inglés, 14): 50 da margen de sobra
    @Column(name = "texto", length = LONGITUD_DEL_TEXTO, nullable = false)
    private String texto;

    // Las relaciones se quedan fuera del equals, el hashCode y el toString que escribe @Data. Una palabra
    // apunta a sus significados y cada significado a su palabra: si los recorrieran, se llamarían el uno
    // al otro sin fin hasta reventar la pila (StackOverflowError).
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "diccionario_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Diccionario diccionario;

    // Al guardar, borrar o quitar de la lista un significado, JPA hace lo mismo en la base de datos.
    // Se leen en el orden en que se guardaron, que es el orden del diccionario: lo exige el contrato.
    @OneToMany(mappedBy = "palabra", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Significado> significados = new ArrayList<>();

    /** Añade un significado y deja apuntadas las dos puntas de la relación, que JPA necesita. */
    public void anadirSignificado(String texto) {
        Significado significado = new Significado();
        significado.setTexto(texto);
        significado.setPalabra(this);
        significados.add(significado);
    }

}
