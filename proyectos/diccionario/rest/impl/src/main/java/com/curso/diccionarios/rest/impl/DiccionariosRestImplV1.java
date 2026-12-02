package com.curso.diccionarios.rest.impl;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.rest.api.DiccionarioDTO;
import com.curso.diccionarios.rest.api.DiccionariosRestApi;
import com.curso.diccionarios.rest.api.PalabraDTO;

/**
 * El controlador REST de diccionarios: traduce cada petición HTTP a una pregunta al
 * suministrador de diccionarios, y su respuesta a los DTO del contrato.
 *
 * No lleva ni una anotación de ruta: las hereda todas de {@link DiccionariosRestApi}.
 *
 * Solo escribe el camino feliz. Cuando algo no está lanza una excepción que dice qué ha
 * pasado, y cuando algo falla deja que la excepción siga su camino: las dos cosas las
 * convierte en respuestas HTTP {@link GestionDeErroresDeDiccionariosRest}, sin un solo
 * try/catch aquí dentro.
 */
@RestController
public class DiccionariosRestImplV1 implements DiccionariosRestApi {

    private final SuministradorDeDiccionarios suministrador;

    /** Spring entrega el suministrador que haya decidido la aplicación: este controlador no sabe cuál es. */
    public DiccionariosRestImplV1(SuministradorDeDiccionarios suministrador) {
        this.suministrador = suministrador;
    }

    @Override
    public ResponseEntity<List<DiccionarioDTO>> listarDiccionarios() throws Exception {
        List<DiccionarioDTO> diccionarios = suministrador.getIdiomasDisponibles2().stream()
                .map(DiccionarioDTO::new)
                .toList();
        return ResponseEntity.ok(diccionarios);
    }

    @Override
    public ResponseEntity<DiccionarioDTO> obtenerDiccionario(String idioma) throws Exception {
        if (!suministrador.tienesDiccionarioDe2(idioma)) {
            throw new IdiomaNoSoportadoException(idioma);
        }
        return ResponseEntity.ok(new DiccionarioDTO(idioma));
    }

    @Override
    public ResponseEntity<PalabraDTO> buscarPalabra(String idioma, String palabra) throws Exception {
        Diccionario diccionario = suministrador.getDiccionarioDe2(idioma)
                .orElseThrow(() -> new IdiomaNoSoportadoException(idioma));
        List<String> significados = diccionario.getSignificados2(palabra)
                .orElseThrow(() -> new PalabraNoEncontradaException(palabra, idioma));
        // El contrato REST promete al menos un significado: si el diccionario no lo cumple, el fallo es suyo
        if (significados.isEmpty()) {
            throw new IllegalStateException("El diccionario de " + idioma + " tiene la palabra " + palabra
                    + " sin ningún significado");
        }
        return ResponseEntity.ok(new PalabraDTO(palabra, idioma, List.copyOf(significados)));
    }

}
