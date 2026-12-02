package com.curso.diccionarios.carga;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

/**
 * Carga en la base de datos los diccionarios de los ficheros cada vez que arranca la
 * aplicación. Basta con que la aplicación lea este paquete: no tiene que hacer nada más.
 *
 * Hace falta con una base de datos que empieza vacía en cada arranque, como una H2 en
 * memoria. Con una que guarde los datos sigue sirviendo, porque la carga es idempotente:
 * solo añade lo que falte.
 *
 * El momento importa. Spring abre el puerto HTTP en cuanto termina de crear los
 * componentes; un ApplicationRunner se ejecutaría DESPUÉS, y mientras durase la carga el
 * servidor contestaría que no hay diccionarios. SmartInitializingSingleton se ejecuta
 * justo al terminar de crear los componentes y ANTES de abrir el puerto: cuando llega la
 * primera petición, los diccionarios ya están. Si la carga falla, el servidor no arranca.
 */
@Component
class CargaInicialDeDiccionarios implements SmartInitializingSingleton {

    private static final Logger REGISTRO = LoggerFactory.getLogger(CargaInicialDeDiccionarios.class);

    private final CargadorDeDiccionarios cargador;

    CargaInicialDeDiccionarios(CargadorDeDiccionarios cargador) {
        this.cargador = cargador;
    }

    @Override
    public void afterSingletonsInstantiated() {
        for (ResultadoDeLaCarga resultado : cargador.cargarTodos()) {
            REGISTRO.info("Diccionario {} cargado: {} palabras nuevas, {} que ya estaban", resultado.idioma(),
                    resultado.palabrasNuevas(), resultado.palabrasQueYaEstaban());
        }
    }

}
