package com.curso.diccionarios.impl.bbdd.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.curso.diccionarios.impl.bbdd.entidades.Diccionario;

/**
 * Las operaciones sobre la tabla de diccionarios. Es solo una interfaz: la clase que
 * hace las consultas la escribe Spring Data a partir del nombre de cada método.
 */
public interface DiccionarioRepository extends JpaRepository<Diccionario, Long> {

    Optional<Diccionario> findByIdioma(String idioma);

    boolean existsByIdioma(String idioma);

}
