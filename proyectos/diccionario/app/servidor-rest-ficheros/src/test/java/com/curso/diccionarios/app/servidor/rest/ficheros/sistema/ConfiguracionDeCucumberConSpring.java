package com.curso.diccionarios.app.servidor.rest.ficheros.sistema;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

import com.curso.diccionarios.app.servidor.rest.ficheros.AplicacionServidor;

import io.cucumber.spring.CucumberContextConfiguration;

/**
 * Le dice a Cucumber que, antes de los escenarios, arranque la aplicación con Spring:
 * la de verdad, con su configuración, en un puerto libre.
 *
 * Se arranca una sola vez para todos los escenarios, porque ninguno la modifica: solo
 * le hacen preguntas.
 */
@CucumberContextConfiguration
@SpringBootTest(classes = AplicacionServidor.class, webEnvironment = WebEnvironment.RANDOM_PORT)
public class ConfiguracionDeCucumberConSpring {
}
