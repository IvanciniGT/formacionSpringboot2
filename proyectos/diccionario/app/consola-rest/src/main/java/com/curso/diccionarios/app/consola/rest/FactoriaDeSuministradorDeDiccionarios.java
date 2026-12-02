package com.curso.diccionarios.app.consola.rest;

import java.util.Map;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.impl.rest.SuministradorDeDiccionariosDesdeRest;

/**
 * Solo existe para decidir QUÉ suministrador de diccionarios usa esta aplicación: el que
 * se los pide a un servidor REST.
 *
 * Es el único sitio donde se nombra la implementación. Frente a la consola de ficheros,
 * esta clase es lo único que cambia de verdad.
 */
final class FactoriaDeSuministradorDeDiccionarios {

    /** La variable de entorno con la dirección del servidor de diccionarios. */
    static final String VARIABLE_CON_LA_URL = "DICCIONARIOS_URL";

    /** Si no se dice otra cosa, el servidor arrancado en la propia máquina, en su puerto de siempre. */
    static final String URL_POR_DEFECTO = "http://localhost:8080";

    private FactoriaDeSuministradorDeDiccionarios() {
    }

    /** No contacta con el servidor al crearse: si no está arrancado, se sabrá en la primera búsqueda. */
    static SuministradorDeDiccionarios crear() {
        return new SuministradorDeDiccionariosDesdeRest(urlDelServidor(System.getenv()));
    }

    /** Recibe las variables de entorno, en vez de leerlas, para poder probarlo sin cambiar el entorno. */
    static String urlDelServidor(Map<String, String> entorno) {
        String url = entorno.get(VARIABLE_CON_LA_URL);
        return url == null || url.isBlank() ? URL_POR_DEFECTO : url.strip();
    }

}
