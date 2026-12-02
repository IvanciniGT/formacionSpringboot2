package com.curso.diccionarios.carga;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import com.curso.diccionarios.impl.ficheros.FicheroDeDiccionario;

/** Un fichero de diccionario escrito en la propia prueba, sin tocar el disco. */
record FicheroEnMemoria(String idioma, String texto) implements FicheroDeDiccionario {

    @Override
    public String getIdioma() {
        return idioma;
    }

    @Override
    public InputStream abrir() {
        return new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8));
    }

}
