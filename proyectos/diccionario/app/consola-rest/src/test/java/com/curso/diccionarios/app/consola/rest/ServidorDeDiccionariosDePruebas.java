package com.curso.diccionarios.app.consola.rest;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.impl.ficheros.SuministradorDeDiccionariosDesdeFicheros;
import com.curso.diccionarios.rest.impl.DiccionariosRestImplV1;

/**
 * Un servidor de diccionarios de verdad para las pruebas de la consola: el controlador
 * real con los diccionarios reales de español e inglés. Es lo mismo que el servidor de
 * ficheros, montado aquí para no depender de que haya uno arrancado.
 */
@SpringBootApplication(scanBasePackageClasses = DiccionariosRestImplV1.class)
class ServidorDeDiccionariosDePruebas {

    @Bean
    SuministradorDeDiccionarios suministradorDeDiccionarios() {
        return new SuministradorDeDiccionariosDesdeFicheros();
    }

}
