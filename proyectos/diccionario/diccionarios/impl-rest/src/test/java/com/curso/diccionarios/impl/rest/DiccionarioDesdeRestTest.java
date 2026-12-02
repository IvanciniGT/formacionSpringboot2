package com.curso.diccionarios.impl.rest;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.pruebas.PruebasDeContratoDeDiccionario;

/**
 * El diccionario que se consulta por HTTP cumple el contrato de cualquier diccionario:
 * las mismas pruebas que pasan el de ficheros y el de base de datos.
 *
 * Cada prueba pone sus palabras en un servidor de verdad (arrancado en un puerto libre)
 * y las pregunta por HTTP.
 */
@SpringBootTest(classes = ServidorDePruebas.class, webEnvironment = WebEnvironment.RANDOM_PORT)
class DiccionarioDesdeRestTest extends PruebasDeContratoDeDiccionario {

    @LocalServerPort
    private int puerto;

    @Autowired
    private SuministradorDeContenidoIntercambiable contenidoDelServidor;

    @Override
    protected Diccionario crearDiccionario(String idioma, Map<String, List<String>> palabras) {
        contenidoDelServidor.poner(Map.of(idioma, palabras));
        return new SuministradorDeDiccionariosDesdeRest("http://localhost:" + puerto).getDiccionarioDe(idioma).orElseThrow();
    }

}
