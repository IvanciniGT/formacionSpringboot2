package com.curso.diccionarios.app.servidor.rest.ficheros;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.curso.diccionarios.rest.impl.DiccionariosRestImplV1;

/**
 * El servidor REST de diccionarios. Como toda aplicación Spring, su main tiene una sola
 * línea: el flujo lo pone Spring (inversión de control).
 *
 * Spring solo encuentra los componentes de los paquetes que lee, y por defecto lee el
 * de esta clase y los de debajo. El controlador está en otro paquete (y en otro jar),
 * así que se le dice que lea también ese. Se hace nombrando una clase y no escribiendo
 * el paquete en un texto: si alguien mueve el controlador, esto deja de compilar en vez
 * de dejar de funcionar en silencio.
 */
@SpringBootApplication(scanBasePackageClasses = { AplicacionServidor.class, DiccionariosRestImplV1.class })
public class AplicacionServidor {

    public static void main(String[] argumentos) {
        SpringApplication.run(AplicacionServidor.class, argumentos);
    }

}
