package com.curso.diccionarios.impl.rest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;

/**
 * Lo que es propio de consultar por HTTP y el contrato del API no puede saber: que el
 * servidor falle, no conteste o no sea un servidor de diccionarios.
 *
 * En todos esos casos el cliente avisa con una excepción. Lo que NO puede hacer es
 * contestar «no hay diccionario» o «esa palabra no existe»: sería mentir.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@SpringBootTest(classes = ServidorDePruebas.class, webEnvironment = WebEnvironment.RANDOM_PORT)
class ServidorQueNoContestaComoDebeTest {

    @LocalServerPort
    private int puerto;

    @Autowired
    private SuministradorDeContenidoIntercambiable contenidoDelServidor;

    private String url() {
        return "http://localhost:" + puerto;
    }

    private static int unPuertoEnElQueNoEscuchaNadie() throws IOException {
        try (ServerSocket libre = new ServerSocket(0)) {
            return libre.getLocalPort();
        }
    }

    @Test
    @DisplayName("Dado un servidor que falla por dentro (500), cuando pregunto si tiene diccionario de español, entonces avisa de que no se ha podido consultar, en vez de contestar que no")
    void unErrorDelServidorNoEsUnNo() {
        // Given
        contenidoDelServidor.averiar();
        SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosDesdeRest(url());

        // When
        ServidorDeDiccionariosNoDisponibleException aviso = assertThrows(ServidorDeDiccionariosNoDisponibleException.class,
                () -> suministrador.tienesDiccionarioDe2("ES"));

        // Then
        assertTrue(aviso.getMessage().contains(url()), aviso.getMessage());
    }

    @Test
    @DisplayName("Dado un servidor que empieza a fallar después de entregar un diccionario, cuando busco una palabra en él, entonces avisa en vez de contestar que no existe")
    void unErrorAlBuscarUnaPalabraNoEsUnNoExiste() throws Exception {
        // Given
        contenidoDelServidor.poner(Map.of("ES", Map.of("melón", List.of("Fruto grande."))));
        Diccionario espanol = new SuministradorDeDiccionariosDesdeRest(url()).getDiccionarioDe2("ES").orElseThrow();
        contenidoDelServidor.averiar();

        // When / Then
        assertThrows(ServidorDeDiccionariosNoDisponibleException.class, () -> espanol.getSignificados2("melón"));
        assertThrows(ServidorDeDiccionariosNoDisponibleException.class, () -> espanol.existe2("melón"));
    }

    @Test
    @DisplayName("Dado un servidor que falla, cuando pido la lista de diccionarios, entonces avisa en vez de entregar una lista vacía")
    void unErrorAlListarNoEsUnaListaVacia() {
        // Given
        contenidoDelServidor.averiar();
        SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosDesdeRest(url());

        // When / Then
        assertThrows(ServidorDeDiccionariosNoDisponibleException.class, suministrador::getIdiomasDisponibles2);
    }

    @ParameterizedTest(name = "«{0}»")
    @NullSource
    @ValueSource(strings = { "", "localhost:8080", "ftp://localhost:8080", "no es una dirección", "http://", "http:///sin-servidor" })
    @DisplayName("Dada una dirección del servidor que no es una dirección http válida, cuando creo el suministrador, entonces la rechaza diciendo cuál y qué espera")
    void rechazaUnaDireccionNoValida(String direccion) {
        // Given: la dirección

        // When
        IllegalArgumentException rechazo = assertThrows(IllegalArgumentException.class,
                () -> new SuministradorDeDiccionariosDesdeRest(direccion));

        // Then
        assertTrue(rechazo.getMessage().contains("http://localhost:8080"), rechazo.getMessage());
    }

    @ParameterizedTest(name = "«{0}»")
    @ValueSource(strings = { "http://localhost:8080", "https://diccionarios.curso", "https://diccionarios.curso:8443" })
    @DisplayName("Dada una dirección http o https con servidor, cuando creo el suministrador, entonces la acepta sin necesidad de que el servidor esté")
    void aceptaUnaDireccionValida(String direccion) {
        // Given: la dirección. No hace falta que haya nadie escuchando en ella

        // When / Then
        assertDoesNotThrow(() -> new SuministradorDeDiccionariosDesdeRest(direccion));
    }

    @Test
    @DisplayName("Dado un servidor que no está arrancado, cuando creo el suministrador, entonces se crea; cuando le pregunto, entonces avisa diciendo a qué dirección intentaba llegar")
    void unServidorParadoSeNotaAlPreguntar() throws Exception {
        // Given
        String nadie = "http://localhost:" + unPuertoEnElQueNoEscuchaNadie();

        // When
        SuministradorDeDiccionarios suministrador = assertDoesNotThrow(() -> new SuministradorDeDiccionariosDesdeRest(nadie));

        // Then
        ServidorDeDiccionariosNoDisponibleException aviso = assertThrows(ServidorDeDiccionariosNoDisponibleException.class,
                () -> suministrador.getDiccionarioDe2("ES"));
        assertTrue(aviso.getMessage().contains(nadie), aviso.getMessage());
        assertTrue(aviso.getMessage().contains("¿Está arrancado?"), aviso.getMessage());
    }

    @Test
    @DisplayName("Dada una dirección que no es la de un servidor de diccionarios, cuando pregunto por un diccionario, entonces avisa de que la dirección está mal en vez de decir que no lo hay")
    void unaDireccionEquivocadaNoEsUnNoHay() {
        // Given: el servidor existe, pero en esa ruta no hay ningún servidor de diccionarios
        contenidoDelServidor.poner(Map.of("ES", Map.of("melón", List.of("Fruto grande."))));
        SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosDesdeRest(url() + "/otra-cosa");

        // When
        ServidorDeDiccionariosNoDisponibleException aviso = assertThrows(ServidorDeDiccionariosNoDisponibleException.class,
                () -> suministrador.tienesDiccionarioDe2("ES"));

        // Then
        assertTrue(aviso.getMessage().contains("¿Está bien la dirección?"), aviso.getMessage());
    }

    @Test
    @DisplayName("Dado un servidor que contesta 404 con algo que no es JSON, cuando pregunto por un diccionario, entonces avisa en vez de decir que no lo hay")
    void unNoEncontradoQueNoEsDelContratoNoEsUnNoHay() {
        // Given
        SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosDesdeRest(url() + "/no-es-json");

        // When / Then
        assertThrows(ServidorDeDiccionariosNoDisponibleException.class, () -> suministrador.tienesDiccionarioDe2("ES"));
    }

    @Test
    @DisplayName("Dado un servidor que contesta 200 sin datos donde el contrato promete una lista, cuando la pido, entonces avisa en vez de inventarse una vacía")
    void unaRespuestaSinDatosNoEsUnaListaVacia() {
        // Given
        SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosDesdeRest(url() + "/sin-datos");

        // When
        ServidorDeDiccionariosNoDisponibleException aviso = assertThrows(ServidorDeDiccionariosNoDisponibleException.class,
                suministrador::getIdiomasDisponibles2);

        // Then
        assertTrue(aviso.getMessage().contains("sin datos"), aviso.getMessage());
    }

}
