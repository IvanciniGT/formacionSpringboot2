package com.curso.diccionarios.carga;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.event.EventListener;

import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;

/**
 * Que una aplicación web con la carga inicial no atiende peticiones hasta haber cargado
 * los diccionarios.
 *
 * Una petición que llegue mientras se cargan no se puede provocar a voluntad: depende de
 * cuánto tarde la carga. Así que se mira en el instante exacto en que el servidor abre su
 * puerto (Spring lo avisa con un WebServerInitializedEvent): en ese momento los dos
 * diccionarios tienen que estar ya en la base de datos.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
// Una aplicación web de verdad (servidor en un puerto libre) que lee este paquete, y por tanto lleva la carga inicial
@SpringBootTest(classes = { AplicacionDePruebas.class, CargaAntesDeAtenderTest.Testigo.class },
        webEnvironment = WebEnvironment.RANDOM_PORT)
class CargaAntesDeAtenderTest {

    /** Apunta cuántos diccionarios había en la base de datos cuando el servidor abrió el puerto. */
    @TestConfiguration
    static class Testigo {

        final List<Long> diccionariosAlAbrirElPuerto = new ArrayList<>();

        @Autowired
        private DiccionarioRepository diccionarios;

        @EventListener
        void alAbrirElPuerto(WebServerInitializedEvent evento) {
            diccionariosAlAbrirElPuerto.add(diccionarios.count());
        }
    }

    @Autowired
    private Testigo testigo;

    @Test
    @DisplayName("Dado el servidor arrancando, cuando abre su puerto para atender peticiones, entonces los diccionarios de español e inglés ya están cargados")
    void cuandoAbreElPuertoLosDiccionariosYaEstan() {
        // Given / When: el servidor ya ha arrancado, y el testigo ha mirado al abrirse el puerto

        // Then
        assertEquals(List.of(2L), testigo.diccionariosAlAbrirElPuerto);
    }

}
