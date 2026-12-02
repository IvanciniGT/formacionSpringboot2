package com.curso.diccionarios.rest.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.jayway.jsonpath.JsonPath;

/**
 * Pruebas de INTEGRACIÓN entre el servidor HTTP y el controlador.
 *
 * Arranca un servidor web de verdad (Tomcat, en un puerto libre) y le hace peticiones
 * HTTP de verdad. Lo que se prueba es la COMUNICACIÓN: que cada URL llega al método que
 * toca con sus parámetros bien leídos, que las respuestas salen en el JSON del contrato
 * y que la gestión de errores está de verdad por delante del controlador.
 *
 * Lo único simulado es el suministrador de diccionarios (con @MockitoBean, que mete el
 * mock de Mockito en Spring en lugar de un suministrador real): los diccionarios no son
 * asunto de esta prueba.
 *
 * Las respuestas se leen como texto y se miran con JsonPath, sin convertirlas a los DTO:
 * así se comprueba el JSON exacto que viaja por la red.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@SpringBootTest(classes = ServidorDePruebas.class, webEnvironment = WebEnvironment.RANDOM_PORT)
class DiccionariosRestIntegracionTest {

    private static final String DICCIONARIOS = "/api/v1/diccionarios";
    private static final String DICCIONARIO = DICCIONARIOS + "/{idioma}";
    private static final String PALABRA = DICCIONARIO + "/palabras/{palabra}";

    @MockitoBean
    private SuministradorDeDiccionarios suministrador;

    // Un cliente HTTP que ya apunta al puerto en el que ha arrancado el servidor
    @Autowired
    private TestRestTemplate cliente;
/*
    Este constructor le invoca JUNIT, no Spring, y JUNIT NO SABE INYECTAR DEPENDENCIAS...
    ESTO FALLARIA... NO NOS QUEDA OTRA MAS QUE PONER @Autowired
    public DiccionariosRestIntegracionTest(TestRestTemplate cliente){
        this.cliente = cliente;
    }
        Aunque... aquí tendría que salir otra duda?
        El @Autowired os dije que solo funciona si? Spring es quien crea la instancia de la clase!
        En este caso la crea JUNIT...
        El @Autowired os dije que solo funciona si? Spring es quien crea la instancia de la clase!
        ^^ ESTO era una verdad a medias!
        Eso es cierto.. sin el SOLO... también funciona cuando quien crea la clase EXPLICITAMENTE LE PIDE A SPRING 
        QUE INYECTE DEPENDENCIAS...
        Y por eso Spring ofrece una librería de integración con JUNIT...
        Para que JUNIT pueda crear la instancia de la clase y delegar en Spring la inyección de las dependencias.
*/
    private static void assertEsJson(ResponseEntity<String> respuesta) {
        assertTrue(MediaType.APPLICATION_JSON.isCompatibleWith(respuesta.getHeaders().getContentType()),
                "Se esperaba JSON y ha llegado " + respuesta.getHeaders().getContentType());
    }

    private static <T> T leer(ResponseEntity<String> respuesta, String ruta) {
        return JsonPath.read(respuesta.getBody(), ruta);
    }

    @Test
    @DisplayName("Dado un suministrador con español e inglés, cuando hago GET de los diccionarios, entonces llega un 200 con un JSON por idioma")
    void listarDiccionariosPorHttp() throws Exception {
        // Given
        given(suministrador.getIdiomasDisponibles2()).willReturn(List.of("ES", "EN"));

        // When
        ResponseEntity<String> respuesta = cliente.getForEntity(DICCIONARIOS, String.class);

        // Then
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEsJson(respuesta);
        assertEquals(List.of(Map.of("idioma", "ES"), Map.of("idioma", "EN")), leer(respuesta, "$"));
    }

    @Test
    @DisplayName("Dado un suministrador con español, cuando hago GET del diccionario de español, entonces el idioma de la URL llega al controlador y vuelve en un 200")
    void obtenerUnDiccionarioPorHttp() throws Exception {
        // Given
        given(suministrador.tienesDiccionarioDe2("ES")).willReturn(true);

        // When
        ResponseEntity<String> respuesta = cliente.getForEntity(DICCIONARIO, String.class, "ES");

        // Then
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("ES", leer(respuesta, "$.idioma"));
    }

    @Test
    @DisplayName("Dado un suministrador sin élfico, cuando hago GET del diccionario de élfico, entonces llega un 404 con el Error del contrato")
    void unIdiomaQueNoHayEsUn404PorHttp() throws Exception {
        // Given
        given(suministrador.tienesDiccionarioDe2("ELF")).willReturn(false);

        // When
        ResponseEntity<String> respuesta = cliente.getForEntity(DICCIONARIO, String.class, "ELF");

        // Then
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertEsJson(respuesta);
        assertEquals("IDIOMA_NO_SOPORTADO", leer(respuesta, "$.codigo"));
        assertEquals("No hay diccionario del idioma ELF.", leer(respuesta, "$.mensaje"));
    }

    @Test
    @DisplayName("Dada una palabra con acento, cuando hago GET de ella, entonces viaja codificada en la URL, el controlador la recibe tal cual y vuelve en un 200 con sus significados")
    void buscarUnaPalabraConAcentoPorHttp() throws Exception {
        // Given
        Diccionario diccionario = mock(Diccionario.class);
        given(suministrador.getDiccionarioDe2("ES")).willReturn(Optional.of(diccionario));
        given(diccionario.getSignificados2("melón")).willReturn(Optional.of(List.of("Fruto grande.", "Persona con pocas luces.")));

        // When
        ResponseEntity<String> respuesta = cliente.getForEntity(PALABRA, String.class, "ES", "melón");

        // Then
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("melón", leer(respuesta, "$.palabra"));
        assertEquals("ES", leer(respuesta, "$.idioma"));
        assertEquals(List.of("Fruto grande.", "Persona con pocas luces."), leer(respuesta, "$.significados"));
        then(diccionario).should().getSignificados2("melón");
    }

    @Test
    @DisplayName("Dado un diccionario de inglés sin «melón», cuando hago GET de «melón» en inglés, entonces llega un 404 con código PALABRA_NO_ENCONTRADA")
    void unaPalabraQueNoEstaEsUn404PorHttp() throws Exception {
        // Given
        Diccionario diccionario = mock(Diccionario.class);
        given(suministrador.getDiccionarioDe2("EN")).willReturn(Optional.of(diccionario));
        given(diccionario.getSignificados2("melón")).willReturn(Optional.empty());

        // When
        ResponseEntity<String> respuesta = cliente.getForEntity(PALABRA, String.class, "EN", "melón");

        // Then
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertEquals("PALABRA_NO_ENCONTRADA", leer(respuesta, "$.codigo"));
        assertEquals("La palabra melón no está en el diccionario de EN.", leer(respuesta, "$.mensaje"));
    }

    @Test
    @DisplayName("Dado un suministrador que falla, cuando hago GET de los diccionarios, entonces llega un 500 con código ERROR_INTERNO y sin detalles de lo que ha fallado")
    void unFalloDelSuministradorEsUn500PorHttp() throws Exception {
        // Given
        given(suministrador.getIdiomasDisponibles2()).willThrow(new IOException("no se puede leer /srv/diccionarios"));

        // When
        ResponseEntity<String> respuesta = cliente.getForEntity(DICCIONARIOS, String.class);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, respuesta.getStatusCode());
        assertEsJson(respuesta);
        assertEquals("ERROR_INTERNO", leer(respuesta, "$.codigo"));
        assertFalse(respuesta.getBody().contains("/srv"), respuesta.getBody());
    }

    @Test
    @DisplayName("Dada una URL que no es del API, cuando hago GET de ella, entonces llega el 404 normal de Spring: la gestión de errores del controlador no la convierte en un 500")
    void unaRutaQueNoExisteNoPasaPorLaGestionDeErrores() {
        // Given: ningún controlador atiende esta ruta

        // When
        ResponseEntity<String> respuesta = cliente.getForEntity("/api/v1/otra-cosa", String.class);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertFalse(respuesta.getBody().contains("ERROR_INTERNO"), respuesta.getBody());
        then(suministrador).shouldHaveNoInteractions();
    }

}
