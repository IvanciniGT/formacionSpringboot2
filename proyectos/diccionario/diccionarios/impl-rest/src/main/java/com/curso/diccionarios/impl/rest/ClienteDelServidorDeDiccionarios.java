package com.curso.diccionarios.impl.rest;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.curso.diccionarios.rest.api.DiccionarioDTO;
import com.curso.diccionarios.rest.api.DiccionariosRestApi;
import com.curso.diccionarios.rest.api.ErrorDTO;
import com.curso.diccionarios.rest.api.PalabraDTO;

/**
 * Las tres llamadas HTTP al servidor de diccionarios, traducidas a Java.
 *
 * Aquí se decide qué significa cada respuesta del servidor. Un 404 con el error del
 * contrato es una respuesta normal (eso no está), y se devuelve como un Optional vacío.
 * Cualquier otra cosa que no sea un 200 (un 500, un servidor que no contesta, una
 * respuesta que no es la del contrato) es que no se ha podido consultar, y es una
 * excepción.
 *
 * Que el 404 traiga el error del contrato importa: con la dirección del servidor mal
 * puesta, la ruta no existe y cualquier servidor contesta 404. Sin mirarlo, el cliente
 * diría «no hay diccionario de español» cuando lo que pasa es que está preguntando a
 * quien no es.
 *
 * Las rutas salen del propio contrato REST ({@link DiccionariosRestApi#RUTA}): si el
 * servidor las cambia, el cliente las cambia con él.
 */
final class ClienteDelServidorDeDiccionarios {

    // Sin límite, una consola se quedaría colgada para siempre esperando a un servidor caído
    private static final Duration TIEMPO_PARA_CONECTAR = Duration.ofSeconds(5);
    private static final Duration TIEMPO_PARA_CONTESTAR = Duration.ofSeconds(10);

    private final String urlDelServidor;
    private final RestClient http;

    ClienteDelServidorDeDiccionarios(String urlDelServidor) {
        this.urlDelServidor = comprobarUrl(urlDelServidor);
        JdkClientHttpRequestFactory conexiones = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(TIEMPO_PARA_CONECTAR).build());
        conexiones.setReadTimeout(TIEMPO_PARA_CONTESTAR);
        this.http = RestClient.builder()
                .baseUrl(urlDelServidor)
                .requestFactory(conexiones)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * Una dirección mal escrita se rechaza al crear el cliente: si no, fallaría en cada
     * consulta, y con un mensaje que no diría que el problema es la dirección.
     */
    private static String comprobarUrl(String url) {
        URI direccion;
        try {
            direccion = URI.create(url);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException(urlNoValida(url), e);
        }
        boolean esHttp = "http".equals(direccion.getScheme()) || "https".equals(direccion.getScheme());
        if (!esHttp || direccion.getHost() == null) {
            throw new IllegalArgumentException(urlNoValida(url));
        }
        return url;
    }

    private static String urlNoValida(String url) {
        return "La dirección del servidor de diccionarios no es válida: «" + url
                + "». Tiene que ser algo como http://localhost:8080";
    }

    List<String> idiomasDisponibles() {
        List<DiccionarioDTO> diccionarios = consultar(() -> http.get().uri(DiccionariosRestApi.RUTA)
                .retrieve()
                .body(new ParameterizedTypeReference<List<DiccionarioDTO>>() {
                }));
        return diccionarios.stream().map(DiccionarioDTO::idioma).toList();
    }

    Optional<DiccionarioDTO> diccionario(String idioma) {
        return siEsta(() -> http.get().uri(DiccionariosRestApi.RUTA + "/{idioma}", idioma)
                .retrieve()
                .body(DiccionarioDTO.class));
    }

    Optional<PalabraDTO> palabra(String idioma, String palabra) {
        return siEsta(() -> http.get().uri(DiccionariosRestApi.RUTA + "/{idioma}/palabras/{palabra}", idioma, palabra)
                .retrieve()
                .body(PalabraDTO.class));
    }

    /** Un 404 del contrato es «no está»: no es un fallo, es la respuesta. */
    private <T> Optional<T> siEsta(Supplier<T> llamada) {
        try {
            return Optional.of(consultar(llamada));
        } catch (ServidorDeDiccionariosNoDisponibleException e) {
            if (!(e.getCause() instanceof HttpClientErrorException.NotFound noEncontrado)) {
                throw e;
            }
            if (esUnNoEstaDelContrato(noEncontrado)) {
                return Optional.empty();
            }
            throw new ServidorDeDiccionariosNoDisponibleException("En " + urlDelServidor
                    + " no contesta un servidor de diccionarios: la ruta no existe. ¿Está bien la dirección?", noEncontrado);
        }
    }

    private static boolean esUnNoEstaDelContrato(HttpClientErrorException.NotFound noEncontrado) {
        ErrorDTO error;
        try {
            error = noEncontrado.getResponseBodyAs(ErrorDTO.class);
        } catch (RuntimeException cuerpoQueNoEsJson) {
            return false;
        }
        return error != null
                && (error.codigo() == ErrorDTO.Codigo.IDIOMA_NO_SOPORTADO || error.codigo() == ErrorDTO.Codigo.PALABRA_NO_ENCONTRADA);
    }

    private <T> T consultar(Supplier<T> llamada) {
        T respuesta;
        try {
            respuesta = llamada.get();
        } catch (ResourceAccessException e) {
            // No ha llegado a contestar: el mensaje técnico («I/O error on GET request...») no le dice nada a nadie
            throw new ServidorDeDiccionariosNoDisponibleException(
                    "No hay respuesta del servidor de diccionarios en " + urlDelServidor + ". ¿Está arrancado?", e);
        } catch (RestClientException e) {
            throw new ServidorDeDiccionariosNoDisponibleException(
                    "No se ha podido consultar el servidor de diccionarios en " + urlDelServidor + ": " + e.getMessage(), e);
        }
        if (respuesta == null) {
            throw new ServidorDeDiccionariosNoDisponibleException(
                    "El servidor de diccionarios en " + urlDelServidor + " ha contestado sin datos", null);
        }
        return respuesta;
    }

}
