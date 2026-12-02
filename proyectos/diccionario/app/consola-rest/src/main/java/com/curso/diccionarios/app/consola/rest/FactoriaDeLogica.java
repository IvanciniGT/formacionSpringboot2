package com.curso.diccionarios.app.consola.rest;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.logica.api.FactoriaDeLogicaDeLaAplicacion;
import com.curso.diccionarios.logica.api.LogicaDeLaAplicacion;
import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.api.SalidaAlUsuario;

/**
 * Solo existe para decidir QUÉ lógica usa esta aplicación.
 *
 * A diferencia de las otras factorías, esta no puede nombrar la implementación: la
 * lógica no publica su clase, solo una factoría que se localiza en el classpath. Así
 * que la decisión se toma en el pom, al poner un proyecto de lógica u otro como
 * dependencia, y aquí solo se le entregan las piezas que necesita.
 */
final class FactoriaDeLogica {

    private FactoriaDeLogica() {
    }

    static LogicaDeLaAplicacion crear(EntradaDelUsuario entrada, SalidaAlUsuario salida,
            SuministradorDeDiccionarios suministrador) {
        return FactoriaDeLogicaDeLaAplicacion.localizar().crear(entrada, salida, suministrador);
    }

}
