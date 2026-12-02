package com.curso.diccionarios.rest.impl;

/**
 * Se ha pedido algo de un idioma del que no hay diccionario.
 *
 * Existe para que el controlador pueda decir «no está» sin saber nada de HTTP: lo
 * convierte en un 404 la {@link GestionDeErroresDeDiccionariosRest}.
 */
public class IdiomaNoSoportadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String idioma;

    public IdiomaNoSoportadoException(String idioma) {
        super("No hay diccionario del idioma " + idioma + ".");
        this.idioma = idioma;
    }

    public String getIdioma() {
        return idioma;
    }

}
