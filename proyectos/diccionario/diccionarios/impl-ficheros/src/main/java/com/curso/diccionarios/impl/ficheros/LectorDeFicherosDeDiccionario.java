package com.curso.diccionarios.impl.ficheros;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Convierte un fichero de diccionario en sus palabras con sus significados.
 *
 * Es estricto: aplica todas las reglas del README y rechaza el fichero entero a la
 * primera que no se cumpla. Un diccionario cargado a medias sería peor que ninguno,
 * porque contestaría «esa palabra no existe» de palabras que sí están en el fichero.
 *
 * Es público desde la 1.2.0 para que quien necesite el contenido entero de un fichero
 * (el programa que lo vuelca a una base de datos, por ejemplo) lo lea con las mismas
 * reglas que este módulo, en vez de escribir su propio lector.
 */
public final class LectorDeFicherosDeDiccionario {

    private static final char SEPARADOR_DE_PALABRA = '=';
    private static final String SEPARADOR_DE_SIGNIFICADOS = "|";
    private static final String COMIENZO_DE_COMENTARIO = "#";
    private static final String MARCA_BOM = "\uFEFF";

    private LectorDeFicherosDeDiccionario() {
    }

    /**
     * Las palabras del fichero, en su orden, con sus significados en su orden.
     *
     * @throws FicheroDeDiccionarioIncorrectoException si el fichero no se puede leer o no cumple el formato
     */
    public static Map<String, List<String>> leer(FicheroDeDiccionario fichero) {
        String idioma = fichero.getIdioma();
        Map<String, List<String>> palabras = new LinkedHashMap<>();
        int numeroDeLinea = 0;
        for (String linea : leerLineas(fichero).toList()) {
            numeroDeLinea++;
            if (linea.isBlank() || linea.startsWith(COMIENZO_DE_COMENTARIO)) {
                continue;
            }
            String palabra = extraerPalabra(idioma, numeroDeLinea, linea);
            List<String> significados = extraerSignificados(idioma, numeroDeLinea, linea);
            if (palabras.putIfAbsent(palabra, significados) != null) {
                throw incorrecto(idioma, numeroDeLinea, linea, "la palabra ya había aparecido en una línea anterior");
            }
        }
        return palabras;
    }

    private static Stream<String> leerLineas(FicheroDeDiccionario fichero) {
        String idioma = fichero.getIdioma();
        try (InputStream contenido = fichero.abrir()) {
            if (contenido == null) {
                throw new FicheroDeDiccionarioIncorrectoException(
                        "El diccionario de " + idioma + " no ha entregado ningún fichero que leer");
            }
            // El decodificador por defecto sustituye en silencio lo que no entiende; este avisa
            String texto = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(contenido.readAllBytes()))
                    .toString();
            // La marca es invisible y no cuenta como espacio: sin esto se quedaría pegada a la primera palabra
            if (texto.startsWith(MARCA_BOM)) {
                throw new FicheroDeDiccionarioIncorrectoException(
                        "El fichero del diccionario de " + idioma + " empieza por la marca BOM; hay que guardarlo sin ella");
            }
            return texto.lines();
        } catch (CharacterCodingException e) {
            throw new FicheroDeDiccionarioIncorrectoException(
                    "El fichero del diccionario de " + idioma + " no está en UTF-8", e);
        } catch (IOException e) {
            throw new FicheroDeDiccionarioIncorrectoException(
                    "No se ha podido leer el fichero del diccionario de " + idioma, e);
        }
    }

    private static String extraerPalabra(String idioma, int numeroDeLinea, String linea) {
        // El separador es el PRIMER '=': un significado puede llevar otros dentro
        int separador = linea.indexOf(SEPARADOR_DE_PALABRA);
        if (separador < 0) {
            throw incorrecto(idioma, numeroDeLinea, linea,
                    "no es una línea vacía, ni un comentario, ni tiene el '=' que separa la palabra de sus significados");
        }
        String palabra = linea.substring(0, separador);
        if (palabra.isBlank()) {
            throw incorrecto(idioma, numeroDeLinea, linea, "no hay palabra delante del '='");
        }
        if (palabra.contains(SEPARADOR_DE_SIGNIFICADOS)) {
            throw incorrecto(idioma, numeroDeLinea, linea, "la palabra contiene '|', reservado para separar significados");
        }
        if (tieneEspaciosAlrededor(palabra)) {
            throw incorrecto(idioma, numeroDeLinea, linea, "la palabra tiene espacios al principio o al final");
        }
        return palabra;
    }

    private static List<String> extraerSignificados(String idioma, int numeroDeLinea, String linea) {
        String resto = linea.substring(linea.indexOf(SEPARADOR_DE_PALABRA) + 1);
        List<String> significados = new ArrayList<>();
        // El -1 conserva los huecos del final: sin él, «a=x|» pasaría por tener un solo significado
        for (String significado : resto.split("\\" + SEPARADOR_DE_SIGNIFICADOS, -1)) {
            if (significado.isBlank()) {
                throw incorrecto(idioma, numeroDeLinea, linea, "la palabra no tiene significados o alguno está vacío");
            }
            if (tieneEspaciosAlrededor(significado)) {
                throw incorrecto(idioma, numeroDeLinea, linea, "un significado tiene espacios al principio o al final");
            }
            significados.add(significado);
        }
        return List.copyOf(significados);
    }

    private static boolean tieneEspaciosAlrededor(String texto) {
        return !texto.equals(texto.strip());
    }

    private static FicheroDeDiccionarioIncorrectoException incorrecto(String idioma, int numeroDeLinea, String linea,
            String motivo) {
        return new FicheroDeDiccionarioIncorrectoException(
                "Diccionario de " + idioma + ", línea " + numeroDeLinea + ": " + motivo + ": «" + linea + "»");
    }

}
