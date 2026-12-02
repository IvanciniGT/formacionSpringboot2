package com.curso.diccionarios.app.consola.rest;

import com.curso.diccionarios.ui.api.SalidaAlUsuario;
import com.curso.diccionarios.ui.impl.consola.SalidaPorConsola;

/**
 * Solo existe para decidir POR DÓNDE le cuenta esta aplicación los resultados al usuario.
 * Es el único sitio donde se nombra la implementación.
 */
final class FactoriaDeSalidaAlUsuario {

    private FactoriaDeSalidaAlUsuario() {
    }

    static SalidaAlUsuario crear() {
        return new SalidaPorConsola();
    }

}
