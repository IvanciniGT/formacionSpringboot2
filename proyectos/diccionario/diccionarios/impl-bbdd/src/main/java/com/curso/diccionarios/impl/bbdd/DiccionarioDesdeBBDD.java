package com.curso.diccionarios.impl.bbdd;

import java.util.List;
import java.util.Optional;

import com.curso.diccionarios.impl.bbdd.entidades.Diccionario;
import com.curso.diccionarios.impl.bbdd.entidades.Significado;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;

/**
 * Un diccionario cuyas palabras están en la base de datos.
 *
 * A diferencia del de ficheros, no carga nada al crearse: cada pregunta es una consulta.
 * Con miles de palabras, cargarlas todas en memoria para buscar una no compensa.
 *
 * Implementa la interfaz Diccionario del API, que se llama igual que la entidad de este
 * paquete. Por eso la del API se escribe con su paquete completo.
 */
public class DiccionarioDesdeBBDD implements com.curso.diccionarios.api.Diccionario {

    private final Diccionario diccionario;
    private final PalabraRepository palabras;

    public DiccionarioDesdeBBDD(Diccionario diccionario, PalabraRepository palabras) {
        this.diccionario = diccionario;
        this.palabras = palabras;
    }

    @Override
    public String getIdioma() {
        return diccionario.getIdioma();
    }

    @Override
    public boolean existe(String palabra) {
        return palabras.existsByDiccionarioAndTexto(diccionario, palabra);
    }

    @Override
    public Optional<List<String>> getSignificados(String palabra) {
        return palabras.findByDiccionarioAndTexto(diccionario, palabra)
                .map(encontrada -> encontrada.getSignificados().stream().map(Significado::getTexto).toList());
    }

}
