package com.curso.diccionarios.carga;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.curso.diccionarios.impl.bbdd.SuministradorDeDiccionariosDesdeBBDD;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;

/**
 * Que la carga inicial se hace sola al arrancar: la prueba no llama a nada, y al
 * empezar los diccionarios ya están en la base de datos.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@DataJpaTest
@Import({ CargadorDeDiccionarios.class, CargaInicialDeDiccionarios.class })
class CargaInicialDeDiccionariosTest {

    @Autowired
    private DiccionarioRepository diccionarios;

    @Autowired
    private PalabraRepository palabras;

    @Test
    @DisplayName("Dados los diccionarios de español e inglés en el classpath, cuando arranca una aplicación con la carga inicial, entonces ya están en la base de datos sin que nadie los cargue")
    void alArrancarLosDiccionariosYaEstanCargados() throws Exception {
        // Given / When: Spring ha arrancado la aplicación de la prueba, con la carga inicial

        // Then
        assertEquals(Set.of("ES", "EN"),
                Set.copyOf(new SuministradorDeDiccionariosDesdeBBDD(diccionarios, palabras).getIdiomasDisponibles2()));
    }

}
