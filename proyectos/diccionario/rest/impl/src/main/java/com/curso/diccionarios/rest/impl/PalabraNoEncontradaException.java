package com.curso.diccionarios.rest.impl;

/**
 * Hay diccionario del idioma, pero la palabra no está en él.
 *
 * Igual que {@link IdiomaNoSoportadoException}: el controlador dice qué ha pasado y la
 * {@link GestionDeErroresDeDiccionariosRest} decide cómo se cuenta por HTTP.
 */
public class PalabraNoEncontradaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String palabra;
    private final String idioma;

    public PalabraNoEncontradaException(String palabra, String idioma) {
        super("La palabra " + palabra + " no está en el diccionario de " + idioma + ".");
        this.palabra = palabra;
        this.idioma = idioma;
    }

    public String getPalabra() {
        return palabra;
    }

    public String getIdioma() {
        return idioma;
    }

}
