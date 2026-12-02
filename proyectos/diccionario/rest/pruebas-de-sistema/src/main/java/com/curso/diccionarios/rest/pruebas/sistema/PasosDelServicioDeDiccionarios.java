package com.curso.diccionarios.rest.pruebas.sistema;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.jayway.jsonpath.JsonPath;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

/**
 * Lo que hace cada frase de los escenarios.
 *
 * Cucumber busca, para cada línea del escenario, el método cuya expresión encaja con
 * ella, y le pasa como argumentos lo que hay en el hueco de cada {string} o {int}. La
 * palabra clave (Dado, Cuando, Entonces, Y) solo sirve para leerlo: una línea que
 * empieza por «Y» se ejecuta con el método que tenga esa frase, sea cual sea su anotación.
 *
 * Cucumber crea una instancia nueva de esta clase para cada escenario, así que la
 * respuesta guardada en un escenario no se cuela en el siguiente. Spring le inyecta lo
 * que pida, como a cualquier otro componente.
 *
 * Solo habla con el servidor por HTTP y con el suministrador por su interfaz: no sabe
 * qué aplicación tiene delante. Por eso sirve igual para el servidor de ficheros que
 * para el de base de datos. Cada aplicación pone lo único que es suyo: cómo arrancarla.
 */
public class PasosDelServicioDeDiccionarios {

    @Autowired
    private TestRestTemplate cliente;

    @Autowired
    private SuministradorDeDiccionarios suministrador;

    private ResponseEntity<String> respuesta;

    private <T> T leer(String ruta) {
        return JsonPath.read(respuesta.getBody(), ruta);
    }

    @Dado("el servicio de diccionarios arrancado con los diccionarios de español e inglés")
    public void elServicioArrancadoConEspanolEIngles() throws Exception {
        // Los escenarios cuentan con estos diccionarios: si faltaran, mejor saberlo aquí que en cada paso
        List<String> idiomas = suministrador.getIdiomasDisponibles2();
        assertTrue(idiomas.containsAll(List.of("ES", "EN")), "El servidor ha arrancado con los idiomas " + idiomas);
    }

    @Cuando("pido la lista de diccionarios")
    public void pidoLaListaDeDiccionarios() {
        respuesta = cliente.getForEntity("/api/v1/diccionarios", String.class);
    }

    @Cuando("pido el diccionario {string}")
    public void pidoElDiccionario(String idioma) {
        respuesta = cliente.getForEntity("/api/v1/diccionarios/{idioma}", String.class, idioma);
    }

    @Cuando("busco la palabra {string} en el diccionario {string}")
    public void buscoLaPalabra(String palabra, String idioma) {
        respuesta = cliente.getForEntity("/api/v1/diccionarios/{idioma}/palabras/{palabra}", String.class, idioma, palabra);
    }

    @Cuando("pido la documentación del API")
    public void pidoLaDocumentacionDelApi() {
        respuesta = cliente.getForEntity("/v3/api-docs", String.class);
    }

    @Cuando("abro la página de Swagger")
    public void abroLaPaginaDeSwagger() {
        respuesta = cliente.getForEntity("/swagger-ui/index.html", String.class);
    }

    @Entonces("la respuesta es un {int}")
    public void laRespuestaEsUn(int estado) {
        assertEquals(estado, respuesta.getStatusCode().value(), "Respuesta recibida: " + respuesta.getBody());
    }

    @Entonces("la lista contiene los idiomas:")
    public void laListaContieneLosIdiomas(List<String> idiomas) {
        List<String> recibidos = leer("$[*].idioma");
        assertTrue(recibidos.containsAll(idiomas), "Han llegado los idiomas " + recibidos);
    }

    @Entonces("el diccionario es el de {string}")
    public void elDiccionarioEsElDe(String idioma) {
        assertEquals(idioma, leer("$.idioma"));
    }

    @Entonces("la palabra encontrada es {string} en {string}")
    public void laPalabraEncontradaEs(String palabra, String idioma) {
        assertEquals(palabra, leer("$.palabra"));
        assertEquals(idioma, leer("$.idioma"));
    }

    @Entonces("alguno de sus significados contiene {string}")
    public void algunoDeSusSignificadosContiene(String texto) {
        List<String> significados = leer("$.significados");
        // Sin distinguir mayúsculas: lo que importa es el significado, no si empieza la frase
        String buscado = texto.toLowerCase(Locale.ROOT);
        assertTrue(significados.stream().anyMatch(s -> s.toLowerCase(Locale.ROOT).contains(buscado)),
                "Ninguno de estos significados contiene «" + texto + "»: " + significados);
    }

    @Entonces("el código de error es {string}")
    public void elCodigoDeErrorEs(String codigo) {
        assertEquals(codigo, leer("$.codigo"));
    }

    @Entonces("la documentación se titula {string}")
    public void laDocumentacionSeTitula(String titulo) {
        assertEquals(titulo, leer("$.info.title"));
    }

    @Entonces("la documentación recoge la ruta {string}")
    public void laDocumentacionRecogeLaRuta(String ruta) {
        Map<String, Object> rutas = leer("$.paths");
        assertTrue(rutas.containsKey(ruta), "La documentación recoge las rutas " + rutas.keySet());
    }

    @Entonces("la respuesta es una página web")
    public void laRespuestaEsUnaPaginaWeb() {
        assertTrue(MediaType.TEXT_HTML.isCompatibleWith(respuesta.getHeaders().getContentType()),
                "Ha llegado " + respuesta.getHeaders().getContentType());
    }

}
