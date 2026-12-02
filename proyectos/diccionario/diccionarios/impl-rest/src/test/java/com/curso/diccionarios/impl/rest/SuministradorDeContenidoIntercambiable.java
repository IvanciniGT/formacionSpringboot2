package com.curso.diccionarios.impl.rest;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;

/**
 * El suministrador que hay detrás del servidor de pruebas. Cada prueba le pone los
 * diccionarios que necesita (o le dice que falle), sin tener que arrancar otro servidor.
 */
@Component
class SuministradorDeContenidoIntercambiable implements SuministradorDeDiccionarios {

    private volatile Map<String, Map<String, List<String>>> contenido = Map.of();
    private volatile boolean averiado;

    void poner(Map<String, Map<String, List<String>>> diccionarios) {
        this.contenido = Map.copyOf(diccionarios);
        this.averiado = false;
    }

    void averiar() {
        this.averiado = true;
    }

    private void fallarSiEstaAveriado() {
        if (averiado) {
            throw new IllegalStateException("Avería programada por la prueba");
        }
    }

    @Override
    public List<String> getIdiomasDisponibles() {
        fallarSiEstaAveriado();
        return List.copyOf(contenido.keySet());
    }

    @Override
    public boolean tienesDiccionarioDe(String idioma) {
        fallarSiEstaAveriado();
        return contenido.containsKey(idioma);
    }

    @Override
    public Optional<Diccionario> getDiccionarioDe(String idioma) {
        fallarSiEstaAveriado();
        Map<String, List<String>> palabras = contenido.get(idioma);
        if (palabras == null) {
            return Optional.empty();
        }
        return Optional.of(new Diccionario() {
            @Override
            public String getIdioma() {
                return idioma;
            }

            @Override
            public boolean existe(String palabra) {
                fallarSiEstaAveriado();
                return palabras.containsKey(palabra);
            }

            @Override
            public Optional<List<String>> getSignificados(String palabra) {
                fallarSiEstaAveriado();
                return Optional.ofNullable(palabras.get(palabra));
            }
        });
    }

}
