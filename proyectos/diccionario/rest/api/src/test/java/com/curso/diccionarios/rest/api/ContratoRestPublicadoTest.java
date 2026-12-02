package com.curso.diccionarios.rest.api;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Comprueba lo que el contrato PUBLICA de verdad, no lo que parece que dice al leerlo:
 * que un controlador que lo implemente atiende en las rutas previstas, y que springdoc
 * saca de sus anotaciones la documentación OpenAPI esperada.
 *
 * Las anotaciones son declaraciones: compilan aunque estén mal puestas. La única forma
 * de saber que funcionan es arrancar Spring y mirar.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@SpringBootTest(classes = ServicioDePruebas.class)
@AutoConfigureMockMvc
class ContratoRestPublicadoTest {

    private static final String DOCUMENTACION = "/v3/api-docs";
    private static final String RUTA_DE_PALABRA = "$.paths['/api/v1/diccionarios/{idioma}/palabras/{palabra}'].get";
    private static final String RUTA_DE_DICCIONARIO = "$.paths['/api/v1/diccionarios/{idioma}'].get";
    private static final String RUTA_DE_LISTADO = "$.paths['/api/v1/diccionarios'].get";

    @Autowired
    private MockMvc servicio;

    private ResultActions cuandoPidoLaDocumentacion() throws Exception {
        return servicio.perform(get(DOCUMENTACION)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Dado un controlador que implementa el contrato, cuando pido el listado, entonces atiende en /api/v1/diccionarios y contesta JSON")
    void elListadoSeAtiendeEnSuRuta() throws Exception {
        // Given: el controlador de pruebas, que no tiene ni una anotación de ruta propia

        // When
        ResultActions respuesta = servicio.perform(get("/api/v1/diccionarios"));

        // Then
        respuesta.andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].idioma").value("ES"));
    }

    @Test
    @DisplayName("Dado un controlador que implementa el contrato, cuando pido un diccionario, entonces el idioma de la ruta le llega al método")
    void elDiccionarioSeAtiendeEnSuRuta() throws Exception {
        // Given: el controlador de pruebas

        // When
        ResultActions respuesta = servicio.perform(get("/api/v1/diccionarios/EN"));

        // Then
        respuesta.andExpect(status().isOk()).andExpect(jsonPath("$.idioma").value("EN"));
    }

    @Test
    @DisplayName("Dado un controlador que implementa el contrato, cuando busco una palabra con acento, entonces idioma y palabra le llegan cada uno en su sitio")
    void laPalabraSeAtiendeEnSuRuta() throws Exception {
        // Given: el controlador de pruebas

        // When
        ResultActions respuesta = servicio.perform(get("/api/v1/diccionarios/{idioma}/palabras/{palabra}", "ES", "melón"));

        // Then
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.palabra").value("melón"))
                .andExpect(jsonPath("$.idioma").value("ES"))
                .andExpect(jsonPath("$.significados[0]").value("Significado de pruebas."));
    }

    @Test
    @DisplayName("Dado el contrato, cuando pido la documentación, entonces lleva el título, la versión y la descripción del API")
    void laDocumentacionPresentaElApi() throws Exception {
        // Given: las anotaciones del contrato

        // When
        ResultActions documentacion = cuandoPidoLaDocumentacion();

        // Then
        documentacion.andExpect(jsonPath("$.info.title").value("API de diccionarios"))
                .andExpect(jsonPath("$.info.version").value("1.0.0"))
                .andExpect(jsonPath("$.info.description").isNotEmpty())
                .andExpect(jsonPath("$.servers.length()").value(1))
                .andExpect(jsonPath("$.servers[0].url").value("/"))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Diccionarios")));
    }

    @Test
    @DisplayName("Dado el contrato, cuando pido la documentación, entonces están las tres operaciones, y ninguna ruta más")
    void laDocumentacionRecogeLasTresOperaciones() throws Exception {
        // Given: las anotaciones del contrato

        // When
        ResultActions documentacion = cuandoPidoLaDocumentacion();

        // Then
        documentacion.andExpect(jsonPath("$.paths.length()").value(3))
                .andExpect(jsonPath(RUTA_DE_LISTADO + ".operationId").value("listarDiccionarios"))
                .andExpect(jsonPath(RUTA_DE_DICCIONARIO + ".operationId").value("obtenerDiccionario"))
                .andExpect(jsonPath(RUTA_DE_PALABRA + ".operationId").value("buscarPalabra"))
                .andExpect(jsonPath(RUTA_DE_LISTADO + ".summary").isNotEmpty())
                .andExpect(jsonPath(RUTA_DE_DICCIONARIO + ".summary").isNotEmpty())
                .andExpect(jsonPath(RUTA_DE_PALABRA + ".summary").isNotEmpty())
                .andExpect(jsonPath(RUTA_DE_PALABRA + ".tags[0]").value("Diccionarios"));
    }

    @Test
    @DisplayName("Dado el contrato, cuando pido la documentación de la búsqueda, entonces explica sus dos parámetros y da un ejemplo de cada uno")
    void laBusquedaDocumentaSusParametros() throws Exception {
        // Given: las anotaciones del contrato

        // When
        ResultActions documentacion = cuandoPidoLaDocumentacion();

        // Then
        documentacion.andExpect(jsonPath(RUTA_DE_PALABRA + ".parameters[*].name", containsInAnyOrder("idioma", "palabra")))
                .andExpect(jsonPath(RUTA_DE_PALABRA + ".parameters[?(@.name=='idioma')].in").value("path"))
                .andExpect(jsonPath(RUTA_DE_PALABRA + ".parameters[?(@.name=='idioma')].required").value(true))
                .andExpect(jsonPath(RUTA_DE_PALABRA + ".parameters[?(@.name=='idioma')].example").value("ES"))
                .andExpect(jsonPath(RUTA_DE_PALABRA + ".parameters[?(@.name=='palabra')].example").value("melón"))
                .andExpect(jsonPath(RUTA_DE_PALABRA + ".parameters[?(@.name=='palabra')].description").isNotEmpty());
    }

    @Test
    @DisplayName("Dado el contrato, cuando pido la documentación de la búsqueda, entonces el 200 devuelve una Palabra y el 404 un Error con sus dos ejemplos")
    void laBusquedaDocumentaSusRespuestas() throws Exception {
        // Given: las anotaciones del contrato

        // When
        ResultActions documentacion = cuandoPidoLaDocumentacion();

        // Then
        String respuestas = RUTA_DE_PALABRA + ".responses";
        documentacion.andExpect(jsonPath(respuestas + ".length()").value(3))
                .andExpect(jsonPath(respuestas + "['200'].content['application/json'].schema['$ref']")
                        .value("#/components/schemas/Palabra"))
                .andExpect(jsonPath(respuestas + "['404'].content['application/json'].schema['$ref']")
                        .value("#/components/schemas/Error"))
                .andExpect(jsonPath(respuestas + "['404'].content['application/json'].examples",
                        hasKey("Idioma no soportado")))
                .andExpect(jsonPath(respuestas + "['404'].content['application/json'].examples",
                        hasKey("Palabra no encontrada")))
                .andExpect(jsonPath(respuestas + "['404'].content['application/json'].examples"
                        + "['Palabra no encontrada'].value.codigo").value("PALABRA_NO_ENCONTRADA"));
    }

    @Test
    @DisplayName("Dado el contrato, cuando pido la documentación de las otras dos operaciones, entonces el listado devuelve una lista de Diccionario y la consulta puede dar 404")
    void lasOtrasOperacionesDocumentanSusRespuestas() throws Exception {
        // Given: las anotaciones del contrato

        // When
        ResultActions documentacion = cuandoPidoLaDocumentacion();

        // Then
        documentacion.andExpect(jsonPath(RUTA_DE_LISTADO + ".responses.length()").value(2))
                .andExpect(jsonPath(RUTA_DE_LISTADO + ".responses['200'].content['application/json'].schema.type").value("array"))
                .andExpect(jsonPath(RUTA_DE_LISTADO + ".responses['200'].content['application/json'].schema.items['$ref']")
                        .value("#/components/schemas/Diccionario"))
                .andExpect(jsonPath(RUTA_DE_DICCIONARIO + ".responses['200'].content['application/json'].schema['$ref']")
                        .value("#/components/schemas/Diccionario"))
                .andExpect(jsonPath(RUTA_DE_DICCIONARIO + ".responses['404'].content['application/json'].schema['$ref']")
                        .value("#/components/schemas/Error"));
    }

    @Test
    @DisplayName("Dado el contrato, cuando pido la documentación, entonces las tres operaciones avisan de que pueden fallar con un 500 que devuelve un Error")
    void todasLasOperacionesDocumentanElErrorInterno() throws Exception {
        // Given: las anotaciones del contrato

        // When
        ResultActions documentacion = cuandoPidoLaDocumentacion();

        // Then
        for (String operacion : new String[] { RUTA_DE_LISTADO, RUTA_DE_DICCIONARIO, RUTA_DE_PALABRA }) {
            String error = operacion + ".responses['500'].content['application/json']";
            documentacion.andExpect(jsonPath(error + ".schema['$ref']").value("#/components/schemas/Error"))
                    .andExpect(jsonPath(error + ".examples['Error interno'].value.codigo").value("ERROR_INTERNO"));
        }
    }

    @Test
    @DisplayName("Dado el contrato, cuando pido la documentación de los datos, entonces cada uno dice qué campos tiene, cuáles son obligatorios y qué códigos de error existen")
    void laDocumentacionDescribeLosDatos() throws Exception {
        // Given: las anotaciones de los DTO

        // When
        ResultActions documentacion = cuandoPidoLaDocumentacion();

        // Then
        String datos = "$.components.schemas";
        documentacion.andExpect(jsonPath(datos + ".Palabra.required", containsInAnyOrder("palabra", "idioma", "significados")))
                .andExpect(jsonPath(datos + ".Palabra.properties.significados.type").value("array"))
                .andExpect(jsonPath(datos + ".Palabra.properties.significados.minItems").value(1))
                .andExpect(jsonPath(datos + ".Palabra.properties.palabra.example").value("melón"))
                .andExpect(jsonPath(datos + ".Diccionario.required", containsInAnyOrder("idioma")))
                .andExpect(jsonPath(datos + ".Error.required", containsInAnyOrder("codigo", "mensaje")))
                .andExpect(jsonPath(datos + "..enum[*]",
                        containsInAnyOrder("IDIOMA_NO_SOPORTADO", "PALABRA_NO_ENCONTRADA", "ERROR_INTERNO")));
    }

}
