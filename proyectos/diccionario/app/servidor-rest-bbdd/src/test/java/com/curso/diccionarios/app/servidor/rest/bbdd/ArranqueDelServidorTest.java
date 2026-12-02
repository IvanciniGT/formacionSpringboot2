package com.curso.diccionarios.app.servidor.rest.bbdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.management.ManagementFactory;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import javax.management.JMX;
import javax.management.ObjectName;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.admin.SpringApplicationAdminMXBean;

/**
 * Que el servidor arranca por su main, igual que con «java -jar», y atiende por HTTP.
 *
 * Las pruebas de sistema arrancan la aplicación a través de Spring y no pasan por el
 * main. Esta sí, con sus argumentos de línea de comandos.
 *
 * El main no devuelve nada con lo que parar el servidor después, así que se le pide a
 * Spring que lo publique por JMX (la consola de gestión de Java): por ahí se pregunta
 * en qué puerto ha arrancado y se le manda parar. Es lo mismo que hace el plugin de
 * Spring Boot para Maven para arrancar y parar aplicaciones.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
class ArranqueDelServidorTest {

    @Test
    @DisplayName("Dados los argumentos de arranque, cuando lanzo el main del servidor, entonces arranca, carga los diccionarios y contesta por HTTP con ellos")
    void arrancaPorSuMainYAtiendePorHttp() throws Exception {
        // Given: un puerto libre cualquiera y la gestión por JMX encendida, con un nombre solo para esta prueba
        ObjectName nombreJmx = new ObjectName("org.springframework.boot:type=Admin,name=ArranqueDelServidorTest");
        String[] argumentos = {
                "--server.port=0",
                // Su propia base de datos: las pruebas de sistema, en esta misma JVM, ya usan la de siempre
                "--spring.datasource.url=jdbc:h2:mem:arranque-del-servidor",
                "--spring.application.admin.enabled=true",
                "--spring.application.admin.jmx-name=" + nombreJmx };

        // When
        AplicacionServidor.main(argumentos);

        SpringApplicationAdminMXBean servidor = JMX.newMXBeanProxy(ManagementFactory.getPlatformMBeanServer(),
                nombreJmx, SpringApplicationAdminMXBean.class);
        try {
            // Then
            assertTrue(servidor.isReady(), "El main ha terminado pero la aplicación no está lista");
            String puerto = servidor.getProperty("local.server.port");
            HttpResponse<String> respuesta = HttpClient.newHttpClient().send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + "/api/v1/diccionarios")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, respuesta.statusCode());
            assertTrue(respuesta.body().contains("\"ES\"") && respuesta.body().contains("\"EN\""), respuesta.body());
        } finally {
            servidor.shutdown();
        }
    }

}
