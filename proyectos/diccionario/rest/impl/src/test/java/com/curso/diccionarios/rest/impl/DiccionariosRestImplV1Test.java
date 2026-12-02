package com.curso.diccionarios.rest.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.rest.api.DiccionarioDTO;
import com.curso.diccionarios.rest.api.PalabraDTO;

/**
 * Pruebas UNITARIAS del controlador: solo el controlador, sin Spring, sin servidor y
 * sin diccionarios de verdad.
 *
 * El suministrador y el diccionario son mocks de Mockito: objetos que no hacen nada
 * hasta que la prueba les dice qué contestar («given»), y que apuntan lo que se les
 * ha preguntado para poder comprobarlo después («then»). Se usa la variante BDD de
 * Mockito porque sus nombres encajan con Given-When-Then.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@ExtendWith(MockitoExtension.class)
class DiccionariosRestImplV1Test {

    @Mock
    private SuministradorDeDiccionarios suministrador;

    @Mock
    private Diccionario diccionario;

    // Mockito crea el controlador pasándole a su constructor el suministrador simulado
    @InjectMocks
    private DiccionariosRestImplV1 controlador;

    @Test
    @DisplayName("Dado un suministrador con diccionarios de español e inglés, cuando listo los diccionarios, entonces devuelve un 200 con uno por idioma, en el mismo orden")
    void listaUnDiccionarioPorIdioma() throws Exception {
        // Given
        given(suministrador.getIdiomasDisponibles2()).willReturn(List.of("ES", "EN"));

        // When
        ResponseEntity<List<DiccionarioDTO>> respuesta = controlador.listarDiccionarios();

        // Then
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(List.of(new DiccionarioDTO("ES"), new DiccionarioDTO("EN")), respuesta.getBody());
    }

    @Test
    @DisplayName("Dado un suministrador sin diccionarios, cuando listo los diccionarios, entonces devuelve un 200 con la lista vacía, no un error")
    void sinDiccionariosDevuelveUnaListaVacia() throws Exception {
        // Given
        given(suministrador.getIdiomasDisponibles2()).willReturn(List.of());

        // When
        ResponseEntity<List<DiccionarioDTO>> respuesta = controlador.listarDiccionarios();

        // Then
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(List.of(), respuesta.getBody());
    }

    @Test
    @DisplayName("Dado un suministrador con diccionario de español, cuando pido el diccionario de español, entonces devuelve un 200 con él")
    void entregaElDiccionarioQueHay() throws Exception {
        // Given
        given(suministrador.tienesDiccionarioDe2("ES")).willReturn(true);

        // When
        ResponseEntity<DiccionarioDTO> respuesta = controlador.obtenerDiccionario("ES");

        // Then
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(new DiccionarioDTO("ES"), respuesta.getBody());
    }

    @Test
    @DisplayName("Dado un suministrador sin diccionario de élfico, cuando pido ese diccionario, entonces avisa de que el idioma no está soportado")
    void avisaDeUnDiccionarioQueNoHay() throws Exception {
        // Given
        given(suministrador.tienesDiccionarioDe2("ELF")).willReturn(false);

        // When
        IdiomaNoSoportadoException aviso = assertThrows(IdiomaNoSoportadoException.class,
                () -> controlador.obtenerDiccionario("ELF"));

        // Then
        assertEquals("ELF", aviso.getIdioma());
    }

    @Test
    @DisplayName("Dado un diccionario de español que tiene «melón», cuando busco «melón» en español, entonces devuelve un 200 con todos sus significados, en su orden")
    void entregaLosSignificadosDeUnaPalabraQueExiste() throws Exception {
        // Given
        List<String> significados = List.of("Fruto grande.", "Persona con pocas luces.");
        given(suministrador.getDiccionarioDe2("ES")).willReturn(Optional.of(diccionario));
        given(diccionario.getSignificados2("melón")).willReturn(Optional.of(significados));

        // When
        ResponseEntity<PalabraDTO> respuesta = controlador.buscarPalabra("ES", "melón");

        // Then
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(new PalabraDTO("melón", "ES", significados), respuesta.getBody());
    }

    @Test
    @DisplayName("Dado un suministrador sin diccionario de élfico, cuando busco una palabra en élfico, entonces avisa del idioma y ni siquiera llega a buscar la palabra")
    void avisaDelIdiomaAntesDeBuscarLaPalabra() throws Exception {
        // Given
        given(suministrador.getDiccionarioDe2("ELF")).willReturn(Optional.empty());

        // When
        IdiomaNoSoportadoException aviso = assertThrows(IdiomaNoSoportadoException.class,
                () -> controlador.buscarPalabra("ELF", "melón"));

        // Then
        assertEquals("ELF", aviso.getIdioma());
        then(diccionario).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("Dado un diccionario de inglés que no tiene «melón», cuando busco «melón» en inglés, entonces avisa de que la palabra no está, diciendo cuál y dónde")
    void avisaDeUnaPalabraQueNoEsta() throws Exception {
        // Given
        given(suministrador.getDiccionarioDe2("EN")).willReturn(Optional.of(diccionario));
        given(diccionario.getSignificados2("melón")).willReturn(Optional.empty());

        // When
        PalabraNoEncontradaException aviso = assertThrows(PalabraNoEncontradaException.class,
                () -> controlador.buscarPalabra("EN", "melón"));

        // Then
        assertEquals("melón", aviso.getPalabra());
        assertEquals("EN", aviso.getIdioma());
    }

    @Test
    @DisplayName("Dado un diccionario que entrega una palabra sin ningún significado, cuando la busco, entonces es un fallo del diccionario y no un 200 que incumpla el contrato")
    void unaPalabraSinSignificadosEsUnFallo() throws Exception {
        // Given
        given(suministrador.getDiccionarioDe2("ES")).willReturn(Optional.of(diccionario));
        given(diccionario.getSignificados2("melón")).willReturn(Optional.of(List.of()));

        // When / Then
        assertThrows(IllegalStateException.class, () -> controlador.buscarPalabra("ES", "melón"));
    }

    @Test
    @DisplayName("Dada una palabra encontrada, cuando el diccionario cambia después su lista, entonces la respuesta ya entregada no cambia")
    void laRespuestaNoDependeDeLaListaDelDiccionario() throws Exception {
        // Given
        List<String> listaDelDiccionario = new ArrayList<>(List.of("Fruto grande."));
        given(suministrador.getDiccionarioDe2("ES")).willReturn(Optional.of(diccionario));
        given(diccionario.getSignificados2("melón")).willReturn(Optional.of(listaDelDiccionario));
        ResponseEntity<PalabraDTO> respuesta = controlador.buscarPalabra("ES", "melón");

        // When
        listaDelDiccionario.add("Añadido después.");

        // Then
        assertEquals(List.of("Fruto grande."), respuesta.getBody().significados());
    }

    @Test
    @DisplayName("Dado un suministrador que falla al listar, cuando listo los diccionarios, entonces el controlador no se traga el fallo: lo deja pasar tal cual")
    void dejaPasarLosFallosAlListar() throws Exception {
        // Given
        IOException fallo = new IOException("se ha caído el disco");
        given(suministrador.getIdiomasDisponibles2()).willThrow(fallo);

        // When
        IOException lanzado = assertThrows(IOException.class, () -> controlador.listarDiccionarios());

        // Then: el mismo fallo, para que quien lo gestione sepa qué ha pasado de verdad
        assertSame(fallo, lanzado);
    }

    @Test
    @DisplayName("Dado un suministrador que falla al consultar un idioma, cuando pido su diccionario, entonces el fallo se deja pasar tal cual")
    void dejaPasarLosFallosAlConsultarUnIdioma() throws Exception {
        // Given
        IOException fallo = new IOException("se ha caído el disco");
        given(suministrador.tienesDiccionarioDe2("ES")).willThrow(fallo);

        // When / Then
        assertSame(fallo, assertThrows(IOException.class, () -> controlador.obtenerDiccionario("ES")));
    }

    @Test
    @DisplayName("Dado un diccionario que falla al buscar, cuando busco una palabra, entonces el fallo se deja pasar tal cual")
    void dejaPasarLosFallosAlBuscar() throws Exception {
        // Given
        IOException fallo = new IOException("se ha caído el disco");
        given(suministrador.getDiccionarioDe2("ES")).willReturn(Optional.of(diccionario));
        given(diccionario.getSignificados2("melón")).willThrow(fallo);

        // When / Then
        assertSame(fallo, assertThrows(IOException.class, () -> controlador.buscarPalabra("ES", "melón")));
    }

}
