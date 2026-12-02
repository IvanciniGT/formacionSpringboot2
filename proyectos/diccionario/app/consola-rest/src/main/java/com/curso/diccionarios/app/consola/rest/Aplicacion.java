package com.curso.diccionarios.app.consola.rest;

import java.util.function.Supplier;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.logica.api.LogicaDeLaAplicacion;
import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.api.SalidaAlUsuario;

/**
 * El ensamblado: junta las piezas y las pone a funcionar. No tiene lógica propia.
 *
 * Aquí solo se habla de interfaces. QUÉ implementación hay detrás de cada una lo
 * deciden las factorías de este mismo proyecto, una por pieza: son el único sitio de
 * toda la aplicación donde se nombran componentes concretos.
 */
public final class Aplicacion {

    static final int TERMINADA_BIEN = 0;
    static final int NO_HA_PODIDO_ARRANCAR = 1;

    private Aplicacion() {
    }

    public static void main(String[] argumentos) {
        System.exit(ejecutar(argumentos));
    }

    /**
     * Hace todo lo que hace la aplicación menos terminar el proceso, para que se pueda
     * probar de punta a punta sin que las pruebas se lleven por delante la JVM.
     *
     * @return el código con el que debe terminar el proceso.
     */
    static int ejecutar(String[] argumentos) {
        return ejecutar(argumentos, FactoriaDeSuministradorDeDiccionarios::crear);
    }

    /**
     * Igual, pero diciéndole cómo conseguir los diccionarios. Existe para poder probar
     * qué pasa cuando no se pueden cargar, sin tener que estropear un diccionario de verdad.
     */
    static int ejecutar(String[] argumentos, Supplier<SuministradorDeDiccionarios> diccionarios) {
        // La salida va la primera: es la única forma de contarle al usuario que lo demás no arranca
        SalidaAlUsuario salida = FactoriaDeSalidaAlUsuario.crear();

        LogicaDeLaAplicacion logica;
        try {
            EntradaDelUsuario entrada = FactoriaDeEntradaDelUsuario.crear(argumentos);
            SuministradorDeDiccionarios suministrador = diccionarios.get();
            logica = FactoriaDeLogica.crear(entrada, salida, suministrador);
        } catch (RuntimeException e) {
            salida.mostrarErrorInesperado("la aplicación no ha podido arrancar (" + e.getMessage() + ")");
            return NO_HA_PODIDO_ARRANCAR;
        }

        // Con línea de comandos hay una sola búsqueda; con una conversación serían las que quiera el usuario
        while (logica.nuevaBusqueda()) {
            // Cada vuelta atiende una búsqueda completa: aquí no queda nada que hacer
        }
        return TERMINADA_BIEN;
    }

}
