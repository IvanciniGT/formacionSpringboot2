package com.curso.diccionarios.carga;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.impl.bbdd.SuministradorDeDiccionariosDesdeBBDD;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;
import com.curso.diccionarios.impl.ficheros.SuministradorDeDiccionariosDesdeFicheros;

/**
 * La carga de los diccionarios de verdad, los que están en el classpath de las pruebas
 * (español e inglés). Comprueba dos cosas que con datos inventados no se ven: que los
 * tamaños de las columnas bastan para todo lo que hay, y que lo que se lee de la base de
 * datos es lo mismo que se lee de los ficheros.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@DataJpaTest
@Import(CargadorDeDiccionarios.class)
class CargaDeLosDiccionariosRealesTest {

    @Autowired
    private CargadorDeDiccionarios cargador;

    @Autowired
    private DiccionarioRepository diccionarios;

    @Autowired
    private PalabraRepository palabras;

    @Test
    @DisplayName("Dados los diccionarios de español e inglés del classpath, cuando los cargo todos, entonces caben enteros y la base de datos dice lo mismo que los ficheros")
    void losDiccionariosRealesCabenYSeLeenIgual() throws Exception {
        // Given
        palabras.deleteAll();
        diccionarios.deleteAll();
        SuministradorDeDiccionarios desdeFicheros = new SuministradorDeDiccionariosDesdeFicheros();

        // When
        List<ResultadoDeLaCarga> resultados = cargador.cargarTodos();

        // Then
        SuministradorDeDiccionarios desdeBBDD = new SuministradorDeDiccionariosDesdeBBDD(diccionarios, palabras);
        assertEquals(2, resultados.size(), resultados.toString());
        assertTrue(resultados.stream().allMatch(r -> r.palabrasNuevas() > 5000 && r.palabrasQueYaEstaban() == 0),
                resultados.toString());
        assertEquals(resultados.stream().mapToLong(ResultadoDeLaCarga::palabrasNuevas).sum(), palabras.count());
        for (String[] busqueda : new String[][] { { "ES", "melón" }, { "ES", "pie" }, { "EN", "apple" }, { "EN", "pie" } }) {
            Optional<List<String>> enFicheros = desdeFicheros.getDiccionarioDe2(busqueda[0]).orElseThrow().getSignificados2(busqueda[1]);
            Optional<List<String>> enBBDD = desdeBBDD.getDiccionarioDe2(busqueda[0]).orElseThrow().getSignificados2(busqueda[1]);
            assertTrue(enFicheros.isPresent(), busqueda[1] + " debería estar en los ficheros");
            assertEquals(enFicheros, enBBDD, busqueda[0] + " " + busqueda[1]);
        }
    }

}
