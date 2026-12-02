package com.curso.diccionarios.app.servidor.rest.ficheros.sistema;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Pruebas de SISTEMA: el servidor entero, arrancado como en producción y con sus
 * diccionarios de verdad, comprobado desde fuera por HTTP.
 *
 * Están escritas en Gherkin, en un lenguaje que puede leer (y escribir) alguien que no
 * programa. Los escenarios y los pasos que los ejecutan están en el proyecto
 * diccionarios-rest-pruebas-de-sistema, porque son los mismos para todos los servidores
 * de diccionarios. Lo único de esta aplicación es cómo arrancarla:
 * {@link ConfiguracionDeCucumberConSpring}.
 *
 * Esta clase no tiene código: solo le dice a Maven que ejecute los escenarios con
 * Cucumber, dónde están y dónde están los pasos (los compartidos y la configuración propia).
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("caracteristicas")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME,
        value = "com.curso.diccionarios.rest.pruebas.sistema, com.curso.diccionarios.app.servidor.rest.ficheros.sistema")
class PruebasDeSistemaTest {
}
