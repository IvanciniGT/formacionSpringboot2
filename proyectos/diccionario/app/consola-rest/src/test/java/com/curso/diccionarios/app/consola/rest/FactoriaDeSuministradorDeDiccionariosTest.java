package com.curso.diccionarios.app.consola.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.curso.diccionarios.impl.rest.SuministradorDeDiccionariosDesdeRest;

/**
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
class FactoriaDeSuministradorDeDiccionariosTest {

    @Test
    @DisplayName("Dado un entorno sin DICCIONARIOS_URL, cuando decido a qué servidor llamar, entonces es el de la propia máquina en el 8080")
    void sinVariableUsaElServidorLocal() {
        // Given
        Map<String, String> entorno = Map.of();

        // When
        String url = FactoriaDeSuministradorDeDiccionarios.urlDelServidor(entorno);

        // Then
        assertEquals("http://localhost:8080", url);
    }

    @Test
    @DisplayName("Dado un entorno con DICCIONARIOS_URL, cuando decido a qué servidor llamar, entonces es ese, sin los espacios de los extremos")
    void conVariableUsaEseServidor() {
        // Given
        Map<String, String> entorno = Map.of("DICCIONARIOS_URL", " http://diccionarios.curso:9090 ");

        // When
        String url = FactoriaDeSuministradorDeDiccionarios.urlDelServidor(entorno);

        // Then
        assertEquals("http://diccionarios.curso:9090", url);
    }

    @ParameterizedTest(name = "«{0}»")
    @ValueSource(strings = { "", "   " })
    @DisplayName("Dado un entorno con DICCIONARIOS_URL vacía, cuando decido a qué servidor llamar, entonces es el de la propia máquina")
    void conVariableVaciaUsaElServidorLocal(String vacia) {
        // Given
        Map<String, String> entorno = Map.of("DICCIONARIOS_URL", vacia);

        // When / Then
        assertEquals("http://localhost:8080", FactoriaDeSuministradorDeDiccionarios.urlDelServidor(entorno));
    }

    @Test
    @DisplayName("Dada la factoría, cuando creo el suministrador, entonces es el que pide los diccionarios por HTTP, y se crea aunque no haya servidor")
    void creaElSuministradorRest() {
        // Given / When / Then
        assertInstanceOf(SuministradorDeDiccionariosDesdeRest.class, FactoriaDeSuministradorDeDiccionarios.crear());
    }

}
