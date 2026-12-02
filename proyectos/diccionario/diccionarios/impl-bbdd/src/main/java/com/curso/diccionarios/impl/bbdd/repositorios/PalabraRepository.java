package com.curso.diccionarios.impl.bbdd.repositorios;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.curso.diccionarios.impl.bbdd.entidades.Diccionario;
import com.curso.diccionarios.impl.bbdd.entidades.Palabra;

/** Las operaciones sobre la tabla de palabras. Igual que la de diccionarios: la implementa Spring Data. */
public interface PalabraRepository extends JpaRepository<Palabra, Long> {

    /**
     * La palabra de ese diccionario, con sus significados ya cargados.
     *
     * Sin el @EntityGraph, JPA traería solo la palabra y los significados los iría a
     * buscar cuando alguien los tocase. Pero para entonces la conexión con la base de
     * datos ya estaría cerrada y fallaría (LazyInitializationException). Así se traen
     * en la misma consulta.
     */
    @EntityGraph(attributePaths = "significados")
    Optional<Palabra> findByDiccionarioAndTexto(Diccionario diccionario, String texto);

    boolean existsByDiccionarioAndTexto(Diccionario diccionario, String texto);

    /**
     * Los textos de todas las palabras de un diccionario, sin cargar las palabras.
     *
     * No hay nombre estándar de JPA para pedir solo una columna, así que la consulta se
     * escribe a mano, en JPQL: se parece a SQL, pero habla de entidades y campos, no de
     * tablas y columnas.
     */
    @Query("select p.texto from Palabra p where p.diccionario = :diccionario")
    Set<String> findTextosByDiccionario(@Param("diccionario") Diccionario diccionario);

}
