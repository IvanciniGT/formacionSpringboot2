package com.curso.diccionarios.impl.bbdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Repository;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;

/**
 * Que el suministrador es un componente de Spring de verdad: que Spring lo encuentra
 * por su anotación, lo crea él solo y le inyecta los repositorios.
 *
 * @DataJpaTest no busca componentes normales, solo lo que tiene que ver con JPA. Aquí
 * se le pide que busque también las clases anotadas con @Repository: si se le quitara
 * la anotación al suministrador, Spring no lo encontraría y esta prueba no arrancaría.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@DataJpaTest(includeFilters = @ComponentScan.Filter(Repository.class))
class SuministradorComoComponenteDeSpringTest {

    // Se pide por su interfaz, como lo pedirá quien lo use: no sabe que detrás hay una base de datos
    @Autowired
    private SuministradorDeDiccionarios suministrador;

    @Autowired
    private DiccionarioRepository diccionarios;

    @Autowired
    private PalabraRepository palabras;

    @Test
    @DisplayName("Dada una base de datos con el diccionario de español, cuando pido a Spring un suministrador de diccionarios, entonces me da el de base de datos, ya conectado a ella")
    void springEntregaElSuministradorDeBaseDeDatos() throws Exception {
        // Given
        BaseDeDatosDePruebas.cargar(Map.of("ES", Map.of("melón", List.of("Fruto grande."))), diccionarios, palabras);

        // When
        List<String> idiomas = suministrador.getIdiomasDisponibles2();

        // Then
        assertInstanceOf(SuministradorDeDiccionariosDesdeBBDD.class, suministrador);
        assertEquals(List.of("ES"), idiomas);
    }

}
