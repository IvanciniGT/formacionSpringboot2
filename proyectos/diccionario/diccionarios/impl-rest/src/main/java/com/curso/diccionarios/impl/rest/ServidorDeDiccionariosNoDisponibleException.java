package com.curso.diccionarios.impl.rest;

/**
 * No se ha podido consultar el servidor de diccionarios: no contesta, ha fallado, o ha
 * contestado algo que no está en el contrato.
 *
 * No es comprobada porque el API de diccionarios no declara excepciones en sus métodos.
 * Quien lo use se entera igual: es una excepción, no una respuesta vacía. Que el servidor
 * no conteste no es lo mismo que «esa palabra no existe», y no se puede contestar igual.
 */
public class ServidorDeDiccionariosNoDisponibleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ServidorDeDiccionariosNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

}
