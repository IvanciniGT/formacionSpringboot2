package com.curso.diccionarios.impl.rest;

import java.util.List;
import java.util.Optional;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;

/**
 * Suministra los diccionarios que tenga un servidor REST de diccionarios, pidiéndoselos
 * por HTTP.
 *
 * Quien lo usa no nota la diferencia con los de ficheros o base de datos: es el mismo
 * API, y cumple las mismas pruebas de contrato. La única diferencia que no se puede
 * esconder es que el servidor puede no contestar: entonces lanza
 * {@link ServidorDeDiccionariosNoDisponibleException}.
 *
 * No consulta nada al crearse: con el servidor caído, se crea igual y falla en la
 * primera pregunta.
 */
public class SuministradorDeDiccionariosDesdeRest implements SuministradorDeDiccionarios {

    private final ClienteDelServidorDeDiccionarios servidor;

    /**
     * @param urlDelServidor la dirección del servidor, sin ruta: por ejemplo {@code http://localhost:8080}
     * @throws IllegalArgumentException si no es una dirección http o https válida
     */
    public SuministradorDeDiccionariosDesdeRest(String urlDelServidor) {
        this.servidor = new ClienteDelServidorDeDiccionarios(urlDelServidor);
    }

    @Override
    public List<String> getIdiomasDisponibles() {
        return servidor.idiomasDisponibles();
    }

    @Override
    public boolean tienesDiccionarioDe(String idioma) {
        return servidor.diccionario(idioma).isPresent();
    }

    @Override
    public Optional<Diccionario> getDiccionarioDe(String idioma) {
        return servidor.diccionario(idioma).map(encontrado -> new DiccionarioDesdeRest(idioma, servidor));
    }

}
