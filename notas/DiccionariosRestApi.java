package com.curso.diccionarios.rest.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
// ResponseEntity es una respuesta HTTP (según Spring)
// Y tienen 2 cosas dentro: 
// 1. El cuerpo de la respuesta (el objeto que queremos devolver)
// 2. El código de estado HTTP (200, 404, 500, etc.)
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * COPIA PARA LAS NOTAS del contrato REST, solo con las anotaciones de Spring.
 * El de verdad está en proyectos/diccionario/rest/api y lleva además las de OpenAPI.
 *
 * El contrato del servicio REST de diccionarios: qué rutas hay, qué se les pasa y qué
 * devuelven.
 *
 * Es una interfaz, y lleva ella las anotaciones, para que el contrato esté escrito una
 * sola vez y en un sitio que no tiene implementación. El controlador que lo implemente
 * hereda las rutas, y si se desvía del contrato no compila.
 */
@RequestMapping("/api/v1/diccionarios")
public interface DiccionariosRestApi {

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    // ESTO ES LO QUE YO DIGO: A esta función se le puede llamar por HTTP usando el método GET, al endpoint /api/v1/diccionarios, y debe devolver JSON
    // QUE HARÁ SPRING cuando lea esto?
    // 1. En un servidor de apps que haya montado, 
    // 2. Configurarlo para que cuando reciba una petición por http método GET en la ruta:
    //    /api/v1/diccionarios
    //    llame a esta función listarDiccionarios() 
    // 3. Capturar la salida de esta función
    // 4. Construir una respuesta HTTP con código de estado que pongamos en el ResponseEntity 
    //    y con el cuerpo. (body HTTP) que incluya un JSON derivado de mi objeto: List<DiccionarioDTO>
    ResponseEntity<List<DiccionarioDTO>> listarDiccionarios();

    @GetMapping(path = "/{idioma}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DiccionarioDTO> obtenerDiccionario(@PathVariable("idioma") String idioma);

    @GetMapping(path = "/{idioma}/palabras/{palabra}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PalabraDTO> buscarPalabra(@PathVariable("idioma") String idioma, @PathVariable("palabra") String palabra);

}

// DRY = Don't Repeat Yourself (No te repitas)
