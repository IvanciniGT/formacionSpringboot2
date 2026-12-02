package com.curso.diccionarios.impl.bbdd;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;

import com.curso.diccionarios.impl.bbdd.entidades.Diccionario;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;

/**
 * Suministra los diccionarios que haya en la base de datos.
 *
 * Es un componente de Spring: si la aplicación lee este paquete, Spring lo crea al
 * arrancar, le pasa los repositorios a su constructor y se lo entrega a quien pida un
 * SuministradorDeDiccionarios. Es @Repository y no @Service porque lo que hace es
 * acceder a datos, no lógica de negocio.
 *
 * No sabe qué base de datos hay detrás ni cómo se conecta: eso lo configura la aplicación.
 *
 * No consulta nada al crearse, así que un diccionario que se añada a la base de datos
 * con la aplicación arrancada aparece sin reiniciarla.
 */
@Repository
public class SuministradorDeDiccionariosDesdeBBDD implements SuministradorDeDiccionarios {

    private final DiccionarioRepository diccionarios;
    private final PalabraRepository palabras;

    public SuministradorDeDiccionariosDesdeBBDD(DiccionarioRepository diccionarios, PalabraRepository palabras) {
        this.diccionarios = diccionarios;
        this.palabras = palabras;
    }

    @Override
    public List<String> getIdiomasDisponibles() {
        return diccionarios.findAll().stream().map(Diccionario::getIdioma).toList();
    }

    @Override
    public boolean tienesDiccionarioDe(String idioma) {
        return diccionarios.existsByIdioma(idioma);
    }

    @Override
    public Optional<com.curso.diccionarios.api.Diccionario> getDiccionarioDe(String idioma) {
        return diccionarios.findByIdioma(idioma).map(encontrado -> new DiccionarioDesdeBBDD(encontrado, palabras));
    }

}
