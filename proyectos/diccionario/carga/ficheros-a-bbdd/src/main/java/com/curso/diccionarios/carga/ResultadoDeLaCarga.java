package com.curso.diccionarios.carga;

/**
 * Lo que ha hecho la carga con un diccionario: cuántas palabras ha añadido y cuántas ha
 * dejado como estaban porque ya estaban en la base de datos.
 */
public record ResultadoDeLaCarga(String idioma, int palabrasNuevas, int palabrasQueYaEstaban) {
}
