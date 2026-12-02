package com.curso.diccionarios.impl.bbdd;

import java.util.List;
import java.util.Map;

import com.curso.diccionarios.impl.bbdd.entidades.Diccionario;
import com.curso.diccionarios.impl.bbdd.entidades.Palabra;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;

/** Deja la base de datos de las pruebas con exactamente los diccionarios que se le piden. */
public final class BaseDeDatosDePruebas {

    private BaseDeDatosDePruebas() {
    }

    public static void vaciar(DiccionarioRepository diccionarios, PalabraRepository palabras) {
        // Primero las palabras (con sus significados): mientras quede alguna, su diccionario no se puede borrar.
        // Cada flush manda los DELETE en ese momento. Dentro de una transacción, JPA los deja para el final
        // y ejecuta antes los INSERT: un diccionario «ES» nuevo chocaría con el «ES» que aún no se ha borrado.
        palabras.deleteAll();
        palabras.flush();
        diccionarios.deleteAll();
        diccionarios.flush();
    }

    /** Recibe los diccionarios como idioma → palabra → significados. */
    public static void cargar(Map<String, Map<String, List<String>>> contenido, DiccionarioRepository diccionarios,
            PalabraRepository palabras) {
        vaciar(diccionarios, palabras);
        contenido.forEach((idioma, palabrasDelIdioma) -> {
            Diccionario diccionario = new Diccionario();
            diccionario.setIdioma(idioma);
            diccionarios.save(diccionario);
            palabrasDelIdioma.forEach((texto, significados) -> {
                Palabra palabra = new Palabra();
                palabra.setTexto(texto);
                palabra.setDiccionario(diccionario);
                significados.forEach(palabra::anadirSignificado);
                palabras.save(palabra);
            });
        });
    }

}
