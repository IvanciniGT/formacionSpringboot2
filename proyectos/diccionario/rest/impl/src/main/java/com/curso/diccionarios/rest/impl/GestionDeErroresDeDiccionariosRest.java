package com.curso.diccionarios.rest.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.curso.diccionarios.rest.api.ErrorDTO;
import com.curso.diccionarios.rest.api.ErrorDTO.Codigo;

/**
 * Convierte en respuestas HTTP las excepciones que salen del controlador de diccionarios.
 *
 * Es AOP: Spring la pone por delante del controlador, como un proxy, y cuando un
 * método suyo lanza una excepción llama al método de aquí que la trate. Así la gestión
 * de errores está escrita una sola vez y el controlador solo escribe el camino feliz.
 *
 * Está limitada a {@link DiccionariosRestImplV1} a propósito. Si atendiera a todos los
 * controladores, su «cualquier otra excepción es un 500» se comería los errores que
 * Spring ya sabe contestar bien, como el 404 de una ruta que no existe.
 */
@RestControllerAdvice(assignableTypes = DiccionariosRestImplV1.class)
public class GestionDeErroresDeDiccionariosRest {

    private static final Logger REGISTRO = LoggerFactory.getLogger(GestionDeErroresDeDiccionariosRest.class);

    static final String MENSAJE_DE_ERROR_INTERNO = "No se han podido consultar los diccionarios. Inténtalo más tarde.";

    @ExceptionHandler(IdiomaNoSoportadoException.class)
    public ResponseEntity<ErrorDTO> idiomaNoSoportado(IdiomaNoSoportadoException e) {
        return responder(HttpStatus.NOT_FOUND, Codigo.IDIOMA_NO_SOPORTADO, e.getMessage());
    }

    @ExceptionHandler(PalabraNoEncontradaException.class)
    public ResponseEntity<ErrorDTO> palabraNoEncontrada(PalabraNoEncontradaException e) {
        return responder(HttpStatus.NOT_FOUND, Codigo.PALABRA_NO_ENCONTRADA, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> errorInterno(Exception e) {
        // Lo que ha pasado de verdad se queda en el registro del servidor; a quien llama no le sirve y
        // a quien quiera atacar el servicio le daría pistas
        REGISTRO.error("Error al atender una petición de diccionarios", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, Codigo.ERROR_INTERNO, MENSAJE_DE_ERROR_INTERNO);
    }

    private static ResponseEntity<ErrorDTO> responder(HttpStatus estado, Codigo codigo, String mensaje) {
        // El tipo se fija aquí porque el error puede llegar antes de que Spring haya decidido cómo contestar
        return ResponseEntity.status(estado).contentType(MediaType.APPLICATION_JSON).body(new ErrorDTO(codigo, mensaje));
    }

}
