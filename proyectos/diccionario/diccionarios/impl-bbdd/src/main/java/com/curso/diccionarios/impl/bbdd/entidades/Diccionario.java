package com.curso.diccionarios.impl.bbdd.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * La fila de un diccionario en la tabla «diccionarios».
 *
 * No guarda la lista de sus palabras: para saber qué diccionarios hay no hace falta
 * cargarlas, y son miles. Las palabras saben de qué diccionario son, y basta con eso.
 */
@Data
@Entity
@Table(name = "diccionarios")
public class Diccionario {

    static final int LONGITUD_DEL_IDIOMA = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Los códigos de hoy son de 2 o 3 letras (ES, EN, ELF). 10 deja sitio para variantes como «es-MX»
    @Column(name = "idioma", length = LONGITUD_DEL_IDIOMA, nullable = false, unique = true)
    private String idioma;

}
