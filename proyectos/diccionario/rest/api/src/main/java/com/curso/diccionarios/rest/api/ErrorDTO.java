package com.curso.diccionarios.rest.api;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Lo que devuelve el servicio cuando no puede entregar lo que se le pide.
 *
 * Lleva un código además del mensaje porque un 404 puede significar dos cosas distintas
 * (no hay diccionario de ese idioma, o lo hay pero la palabra no está) y quien llama
 * necesita distinguirlas sin ponerse a leer un texto pensado para personas.
 *
 * En un error interno el mensaje no cuenta qué ha fallado por dentro: eso se queda en
 * el registro del servidor. Contarlo daría pistas a quien quiera atacarlo.
 */
@Schema(name = "Error", description = "El motivo por el que el servicio no ha podido entregar lo pedido.")
public record ErrorDTO(

        @Schema(description = "El motivo, para que lo interprete un programa.",
                requiredMode = Schema.RequiredMode.REQUIRED)
        Codigo codigo,

        @Schema(description = "El motivo, para que lo lea una persona.",
                example = "No hay diccionario del idioma ELF.", requiredMode = Schema.RequiredMode.REQUIRED)
        String mensaje) {

    @Schema(name = "CodigoDeError")
    public enum Codigo {
        IDIOMA_NO_SOPORTADO,
        PALABRA_NO_ENCONTRADA,
        ERROR_INTERNO
    }

}
