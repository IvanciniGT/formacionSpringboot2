package com.curso.diccionarios.app.servidor.rest.ficheros;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.impl.ficheros.SuministradorDeDiccionariosDesdeFicheros;

/**
 * Decide qué suministrador de diccionarios usa esta aplicación. Es el único sitio donde
 * se nombra: el controlador lo pide por su interfaz y Spring le entrega este.
 *
 * Se hace con @Bean y no poniendo @Component en la clase porque la clase no es de esta
 * aplicación: está en otro proyecto, que no sabe nada de Spring ni tiene por qué.
 */
@Configuration
public class SuministradorDeDiccionariosConfiguration {

    /** Al crearlo lee todos los diccionarios del classpath: si alguno está mal, el servidor no arranca. */
    @Bean
    public SuministradorDeDiccionarios suministradorDeDiccionarios() {
        return new SuministradorDeDiccionariosDesdeFicheros();
    }

}
