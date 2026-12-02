package com.curso.diccionarios.app.consola.rest;

import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.impl.consola.EntradaPorLineaDeComandos;

/**
 * Solo existe para decidir POR DÓNDE le llegan a esta aplicación las búsquedas del usuario.
 *
 * Es el único sitio donde se nombra la implementación. Va separada de la factoría de
 * la salida porque son dos decisiones distintas: se podría preguntar por un sitio y
 * contestar por otro.
 */
final class FactoriaDeEntradaDelUsuario {

    private FactoriaDeEntradaDelUsuario() {
    }

    /** La entrega ya inicializada con los argumentos con los que se arrancó la aplicación. */
    static EntradaDelUsuario crear(String[] argumentos) {
        EntradaDelUsuario entrada = new EntradaPorLineaDeComandos();
        entrada.inicializar(argumentos);
        return entrada;
    }

}
