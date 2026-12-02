package com.curso.diccionarios.impl.bbdd.repositorios;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.curso.diccionarios.impl.bbdd.BaseDeDatosDePruebas;

/**
 * Las consultas escritas a mano en los repositorios. Las que Spring Data deduce del
 * nombre del método ya las ejercitan las pruebas de contrato; estas, al escribirse en
 * JPQL, pueden estar mal escritas y hay que probarlas.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@DataJpaTest
class ConsultasDeLosRepositoriosTest {

    @Autowired
    private DiccionarioRepository diccionarios;

    @Autowired
    private PalabraRepository palabras;

    @Test
    @DisplayName("Dados los diccionarios de español e inglés con «pie» en los dos, cuando pido los textos del de español, entonces salen solo sus palabras")
    void losTextosDeUnDiccionarioSonSoloLosSuyos() {
        // Given
        BaseDeDatosDePruebas.cargar(Map.of(
                "ES", Map.of("pie", List.of("Extremidad."), "melón", List.of("Fruto.")),
                "EN", Map.of("pie", List.of("A baked dish."), "apple", List.of("A fruit."))),
                diccionarios, palabras);

        // When
        Set<String> textos = palabras.findTextosByDiccionario(diccionarios.findByIdioma("ES").orElseThrow());

        // Then
        assertEquals(Set.of("pie", "melón"), textos);
    }

    @Test
    @DisplayName("Dado un diccionario sin palabras, cuando pido sus textos, entonces sale un conjunto vacío")
    void unDiccionarioSinPalabrasNoTieneTextos() {
        // Given
        BaseDeDatosDePruebas.cargar(Map.of("ES", Map.of()), diccionarios, palabras);

        // When
        Set<String> textos = palabras.findTextosByDiccionario(diccionarios.findByIdioma("ES").orElseThrow());

        // Then
        assertEquals(Set.of(), textos);
    }

}
