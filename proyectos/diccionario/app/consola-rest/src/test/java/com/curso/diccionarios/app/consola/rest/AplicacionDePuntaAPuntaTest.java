package com.curso.diccionarios.app.consola.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.curso.diccionarios.impl.rest.SuministradorDeDiccionariosDesdeRest;

/**
 * Pruebas de SISTEMA: la consola entera, con todas sus piezas de verdad, preguntando por
 * HTTP a un servidor de diccionarios de verdad (arrancado aquí en un puerto libre).
 *
 * Son los mismos cuatro casos de uso que pasa la consola de ficheros, con los mismos
 * mensajes: para quien la usa, que los diccionarios estén en otra máquina no cambia nada.
 * Más uno que solo puede pasar aquí: que el servidor no esté.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@SpringBootTest(classes = ServidorDeDiccionariosDePruebas.class, webEnvironment = WebEnvironment.RANDOM_PORT,
        // El servidor no escribe nada en la consola durante las pruebas: la consola la está leyendo la prueba
        properties = { "logging.level.root=warn", "spring.main.banner-mode=off" })
class AplicacionDePuntaAPuntaTest {

    @LocalServerPort
    private int puerto;

    private final ByteArrayOutputStream salidaNormal = new ByteArrayOutputStream();
    private final ByteArrayOutputStream salidaDeErrores = new ByteArrayOutputStream();
    private PrintStream salidaOriginal;
    private PrintStream erroresOriginales;

    @BeforeEach
    void capturarLaConsola() {
        salidaOriginal = System.out;
        erroresOriginales = System.err;
        System.setOut(new PrintStream(salidaNormal, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(salidaDeErrores, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void devolverLaConsola() {
        System.setOut(salidaOriginal);
        System.setErr(erroresOriginales);
    }

    private static List<String> lineasDe(ByteArrayOutputStream escrito) {
        return escrito.toString(StandardCharsets.UTF_8).lines().toList();
    }

    /** La aplicación tal cual, salvo la dirección del servidor: la de la prueba, que no está en el 8080. */
    private int ejecutar(String... argumentos) {
        return Aplicacion.ejecutar(argumentos, () -> new SuministradorDeDiccionariosDesdeRest("http://localhost:" + puerto));
    }

    @Test
    @DisplayName("Caso 1. Dado el servidor con sus diccionarios, cuando busco una palabra que existe en español, entonces muestra sus significados")
    void buscarUnaPalabraQueExiste() {
        // Given: el servidor arrancado con los diccionarios de español e inglés

        // When
        int codigo = ejecutar("melón", "ES");

        // Then
        List<String> lineas = lineasDe(salidaNormal);
        assertEquals(Aplicacion.TERMINADA_BIEN, codigo);
        assertEquals("La palabra «melón» existe en el diccionario de español (ES).", lineas.get(0));
        assertTrue(lineas.get(2).startsWith("  1. "), lineas.get(2));
        assertEquals(List.of(), lineasDe(salidaDeErrores));
    }

    @Test
    @DisplayName("Caso 2. Dado el servidor con sus diccionarios, cuando busco en inglés una palabra que solo está en español, entonces dice que no existe")
    void buscarUnaPalabraQueNoExiste() {
        // Given: «melón», con acento, no es una palabra inglesa

        // When
        int codigo = ejecutar("melón", "EN");

        // Then
        assertEquals(Aplicacion.TERMINADA_BIEN, codigo);
        assertEquals("La palabra «melón» no existe en el diccionario de inglés (EN).", lineasDe(salidaNormal).get(0));
        assertEquals(List.of(), lineasDe(salidaDeErrores));
    }

    @Test
    @DisplayName("Caso 3. Dado el servidor con sus diccionarios, cuando busco en un idioma del que no hay diccionario, entonces dice que no lo tiene")
    void buscarEnUnIdiomaNoSoportado() {
        // Given: el servidor no tiene diccionario de élfico

        // When
        int codigo = ejecutar("melón", "ELF");

        // Then
        assertEquals(Aplicacion.TERMINADA_BIEN, codigo);
        assertEquals(List.of("No tenemos diccionario de «ELF»."), lineasDe(salidaDeErrores));
        assertEquals(List.of(), lineasDe(salidaNormal));
    }

    @Test
    @DisplayName("Caso 4. Dada la aplicación tal cual, con su factoría de verdad, cuando la llamo sin argumentos, entonces explica cómo se usa sin llegar a preguntar al servidor")
    void llamadaIncorrecta() {
        // Given: una línea de comandos vacía. Como no hay nada que buscar, no hace falta servidor

        // When
        int codigo = Aplicacion.ejecutar(new String[] {});

        // Then
        assertEquals(Aplicacion.TERMINADA_BIEN, codigo);
        assertEquals("Uso incorrecto del comando. Debes proporcionar una palabra y un código de idioma.",
                lineasDe(salidaDeErrores).get(0));
    }

    @Test
    @DisplayName("Dada una dirección del servidor mal escrita, cuando arranco la aplicación, entonces dice que no ha podido arrancar y por qué, y termina con código de error")
    void conLaDireccionMalEscritaNoArranca() {
        // Given: lo que pasaría con DICCIONARIOS_URL=localhost:8080 (falta el http://)

        // When
        int codigo = Aplicacion.ejecutar(new String[] { "melón", "ES" },
                () -> new SuministradorDeDiccionariosDesdeRest("localhost:8080"));

        // Then
        assertEquals(Aplicacion.NO_HA_PODIDO_ARRANCAR, codigo);
        String errores = salidaDeErrores.toString(StandardCharsets.UTF_8);
        assertTrue(errores.contains("la aplicación no ha podido arrancar (La dirección del servidor de diccionarios no es válida"),
                errores);
    }

    @Test
    @DisplayName("Dado un servidor que no está arrancado, cuando busco una palabra, entonces dice que no ha podido consultarlo y dónde lo buscaba, en vez de decir que no hay diccionario")
    void conElServidorParadoLoDice() throws IOException {
        // Given
        int puertoSinServidor;
        try (ServerSocket libre = new ServerSocket(0)) {
            puertoSinServidor = libre.getLocalPort();
        }

        // When
        Aplicacion.ejecutar(new String[] { "melón", "ES" },
                () -> new SuministradorDeDiccionariosDesdeRest("http://localhost:" + puertoSinServidor));

        // Then
        String errores = salidaDeErrores.toString(StandardCharsets.UTF_8);
        assertTrue(errores.startsWith("Algo ha fallado y no es culpa tuya: "), errores);
        assertTrue(errores.contains("http://localhost:" + puertoSinServidor + ". ¿Está arrancado?"), errores);
        assertEquals(List.of(), lineasDe(salidaNormal));
    }

}
