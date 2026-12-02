package com.curso.diccionarios.impl.rest;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.curso.diccionarios.rest.impl.DiccionariosRestImplV1;

/**
 * Un servidor de diccionarios de verdad para las pruebas: el mismo controlador que el
 * servidor real, con un suministrador que pone cada prueba.
 *
 * Así el cliente se prueba contra lo que de verdad contesta el servidor (rutas, JSON,
 * códigos de error), no contra lo que alguien ha creído que contesta.
 */
@SpringBootApplication(scanBasePackageClasses = { DiccionariosRestImplV1.class, ServidorDePruebas.class })
class ServidorDePruebas {

    /** Rutas que contestan como no debe contestar un servidor de diccionarios. */
    @RestController
    static class ServidorQueNoCumpleElContrato {

        // Un 200 sin datos donde el contrato promete una lista de diccionarios
        @GetMapping("/sin-datos/api/v1/diccionarios")
        ResponseEntity<Void> sinDatos() {
            return ResponseEntity.ok().build();
        }

        // Un 404 con un cuerpo que no es JSON
        @GetMapping("/no-es-json/api/v1/diccionarios/{idioma}")
        ResponseEntity<String> noEsJson() {
            return ResponseEntity.status(404).body("<html>no encontrado</html>");
        }
    }

}
