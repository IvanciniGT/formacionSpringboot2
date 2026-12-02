package com.curso.diccionarios.impl.rest;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.api.pruebas.PruebasDeContratoDeSuministradorDeDiccionarios;

/**
 * El suministrador que consulta por HTTP cumple el contrato de cualquier suministrador,
 * contra un servidor de verdad.
 */
@SpringBootTest(classes = ServidorDePruebas.class, webEnvironment = WebEnvironment.RANDOM_PORT)
class SuministradorDeDiccionariosDesdeRestTest extends PruebasDeContratoDeSuministradorDeDiccionarios {

    @LocalServerPort
    private int puerto;

    @Autowired
    private SuministradorDeContenidoIntercambiable contenidoDelServidor;

    @Override
    protected SuministradorDeDiccionarios crearSuministrador(Map<String, Map<String, List<String>>> diccionarios) {
        contenidoDelServidor.poner(diccionarios);
        return new SuministradorDeDiccionariosDesdeRest("http://localhost:" + puerto);
    }

}
