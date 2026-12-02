package com.curso.diccionarios.rest.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * El contrato del servicio REST de diccionarios: qué rutas hay, qué se les pasa, qué
 * devuelven y cómo se documenta todo eso.
 *
 * Es una interfaz, y lleva ella las anotaciones (las de Spring y las de OpenAPI), para
 * que el contrato esté escrito una sola vez y en un sitio que no tiene implementación.
 * El controlador que lo implemente hereda rutas y documentación, y si se desvía del
 * contrato no compila. Quien quiera llamar al servicio desde Java puede depender de
 * este proyecto y usar los mismos tipos.
 *
 * Todas las operaciones declaran {@code throws Exception}: lo que hay detrás (ficheros,
 * una base de datos, otro servicio) puede fallar, y el controlador no tiene que tratar
 * cada fallo en cada método. Los traduce a respuestas HTTP un único sitio aparte.
 */
@OpenAPIDefinition(info = @Info(
        title = "API de diccionarios",
        version = "1.0.0",
        description = "Consulta de palabras y sus significados en diccionarios de distintos idiomas."),
        // Sin esto, la documentación apunta a la máquina concreta que la generó
        servers = @Server(url = "/", description = "El mismo servidor que publica esta documentación"))
@Tag(name = "Diccionarios", description = "Qué diccionarios hay y qué palabras contienen.")
// Puesta aquí vale para todas las operaciones: cualquiera puede fallar por dentro
@ApiResponse(responseCode = "500",
        description = "El servicio no ha podido consultar los diccionarios. No es culpa de quien llama:"
                + " puede volver a intentarlo más tarde.",
        content = @Content(schema = @Schema(implementation = ErrorDTO.class),
                examples = @ExampleObject(name = "Error interno", value = DiccionariosRestApi.EJEMPLO_ERROR_INTERNO)))
@RequestMapping(path = DiccionariosRestApi.RUTA, produces = MediaType.APPLICATION_JSON_VALUE)
public interface DiccionariosRestApi {

    /** La versión va en la ruta para poder publicar una v2 sin romper a quien use la v1. */
    String RUTA = "/api/v1/diccionarios";

    @Operation(operationId = "listarDiccionarios",
            summary = "Lista los diccionarios disponibles",
            description = "Devuelve un diccionario por cada idioma que el servicio puede consultar."
                    + " Si no hay ninguno devuelve una lista vacía, no un error.")
    @ApiResponse(responseCode = "200", description = "Los diccionarios disponibles.")
    @GetMapping
    ResponseEntity<List<DiccionarioDTO>> listarDiccionarios() throws Exception;

    @Operation(operationId = "obtenerDiccionario",
            summary = "Consulta si hay diccionario de un idioma",
            description = "Sirve para saber si se puede buscar en un idioma antes de buscar ninguna palabra.")
    @ApiResponse(responseCode = "200", description = "Hay diccionario de ese idioma.")
    @ApiResponse(responseCode = "404", description = "No hay diccionario de ese idioma.",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class),
                    examples = @ExampleObject(name = "Idioma no soportado", value = EJEMPLO_IDIOMA_NO_SOPORTADO)))
    @GetMapping("/{idioma}")
    ResponseEntity<DiccionarioDTO> obtenerDiccionario(
            @Parameter(description = "Código del idioma.", example = "ES")
            @PathVariable("idioma") String idioma) throws Exception;

    @Operation(operationId = "buscarPalabra",
            summary = "Busca una palabra en el diccionario de un idioma",
            description = "La búsqueda es exacta: distingue mayúsculas de minúsculas y letras con acento de letras sin él.")
    @ApiResponse(responseCode = "200", description = "La palabra existe, y estos son sus significados.")
    @ApiResponse(responseCode = "404",
            description = "No hay diccionario de ese idioma, o lo hay pero la palabra no está en él."
                    + " El campo `codigo` dice cuál de las dos cosas ha pasado.",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class),
                    examples = {
                            @ExampleObject(name = "Idioma no soportado", value = EJEMPLO_IDIOMA_NO_SOPORTADO),
                            @ExampleObject(name = "Palabra no encontrada", value = EJEMPLO_PALABRA_NO_ENCONTRADA) }))
    @GetMapping("/{idioma}/palabras/{palabra}")
    ResponseEntity<PalabraDTO> buscarPalabra(
            @Parameter(description = "Código del idioma del diccionario en el que buscar.", example = "ES")
            @PathVariable("idioma") String idioma,
            @Parameter(description = "La palabra que se busca.", example = "melón")
            @PathVariable("palabra") String palabra) throws Exception;

    String EJEMPLO_IDIOMA_NO_SOPORTADO = """
            {"codigo": "IDIOMA_NO_SOPORTADO", "mensaje": "No hay diccionario del idioma ELF."}""";

    String EJEMPLO_PALABRA_NO_ENCONTRADA = """
            {"codigo": "PALABRA_NO_ENCONTRADA", "mensaje": "La palabra archilococo no está en el diccionario de ES."}""";

    String EJEMPLO_ERROR_INTERNO = """
            {"codigo": "ERROR_INTERNO", "mensaje": "No se han podido consultar los diccionarios. Inténtalo más tarde."}""";

}
