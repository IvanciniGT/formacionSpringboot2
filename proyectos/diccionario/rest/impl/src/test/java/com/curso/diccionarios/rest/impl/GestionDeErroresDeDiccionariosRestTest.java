package com.curso.diccionarios.rest.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.curso.diccionarios.rest.api.ErrorDTO;
import com.curso.diccionarios.rest.api.ErrorDTO.Codigo;

/**
 * Pruebas UNITARIAS de la gestión de errores: qué respuesta da a cada excepción,
 * llamándola directamente, sin Spring.
 *
 * Que Spring la ponga de verdad por delante del controlador lo comprueban las pruebas
 * de integración.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
class GestionDeErroresDeDiccionariosRestTest {

    private final GestionDeErroresDeDiccionariosRest gestion = new GestionDeErroresDeDiccionariosRest();

    @Test
    @DisplayName("Dado un idioma sin diccionario, cuando lo gestiono, entonces es un 404 con código IDIOMA_NO_SOPORTADO")
    void unIdiomaNoSoportadoEsUn404() {
        // Given
        IdiomaNoSoportadoException aviso = new IdiomaNoSoportadoException("ELF");

        // When
        ResponseEntity<ErrorDTO> respuesta = gestion.idiomaNoSoportado(aviso);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, respuesta.getHeaders().getContentType());
        assertEquals(new ErrorDTO(Codigo.IDIOMA_NO_SOPORTADO, "No hay diccionario del idioma ELF."), respuesta.getBody());
    }

    @Test
    @DisplayName("Dada una palabra que no está, cuando lo gestiono, entonces es un 404 con código PALABRA_NO_ENCONTRADA")
    void unaPalabraNoEncontradaEsUn404() {
        // Given
        PalabraNoEncontradaException aviso = new PalabraNoEncontradaException("melón", "EN");

        // When
        ResponseEntity<ErrorDTO> respuesta = gestion.palabraNoEncontrada(aviso);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertEquals(new ErrorDTO(Codigo.PALABRA_NO_ENCONTRADA, "La palabra melón no está en el diccionario de EN."),
                respuesta.getBody());
    }

    @Test
    @DisplayName("Dado cualquier otro fallo, cuando lo gestiono, entonces es un 500 con código ERROR_INTERNO que no cuenta qué ha fallado por dentro")
    void cualquierOtroFalloEsUn500SinDetalles() {
        // Given
        IOException fallo = new IOException("no se puede leer /srv/diccionarios/es.txt");

        // When
        ResponseEntity<ErrorDTO> respuesta = gestion.errorInterno(fallo);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, respuesta.getStatusCode());
        assertEquals(Codigo.ERROR_INTERNO, respuesta.getBody().codigo());
        assertEquals(GestionDeErroresDeDiccionariosRest.MENSAJE_DE_ERROR_INTERNO, respuesta.getBody().mensaje());
        assertFalse(respuesta.getBody().mensaje().contains("/srv"), "El mensaje no puede enseñar detalles internos");
    }

}
