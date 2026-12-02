package com.curso.diccionarios.impl.rest;

import java.util.List;
import java.util.Optional;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.rest.api.PalabraDTO;

/**
 * Un diccionario que está en el servidor. No guarda nada: cada pregunta es una petición
 * HTTP, así que lo que contesta es siempre lo que el servidor tiene en ese momento.
 */
final class DiccionarioDesdeRest implements Diccionario {

    private final String idioma;
    private final ClienteDelServidorDeDiccionarios servidor;

    DiccionarioDesdeRest(String idioma, ClienteDelServidorDeDiccionarios servidor) {
        this.idioma = idioma;
        this.servidor = servidor;
    }

    @Override
    public String getIdioma() {
        return idioma;
    }

    @Override
    public boolean existe(String palabra) {
        return servidor.palabra(idioma, palabra).isPresent();
    }

    @Override
    public Optional<List<String>> getSignificados(String palabra) {
        return servidor.palabra(idioma, palabra).map(PalabraDTO::significados);
    }

}
