package com.curso.diccionarios.carga;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.curso.diccionarios.impl.bbdd.entidades.Diccionario;
import com.curso.diccionarios.impl.bbdd.entidades.Palabra;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;
import com.curso.diccionarios.impl.ficheros.FicheroDeDiccionario;
import com.curso.diccionarios.impl.ficheros.FicheroDeDiccionarioIncorrectoException;
import com.curso.diccionarios.impl.ficheros.LectorDeFicherosDeDiccionario;

/**
 * Vuelca en la base de datos los diccionarios que hay en ficheros.
 *
 * Es IDEMPOTENTE: cargar dos veces lo mismo deja la base de datos igual que cargarlo una.
 * Una palabra que ya está en su diccionario se deja como está; solo se añaden las que
 * faltan. Así se puede lanzar en cada arranque, o volver a lanzar con una versión nueva
 * de un diccionario que traiga palabras de más.
 *
 * Es TODO O NADA: primero lee y comprueba todos los ficheros, y solo entonces escribe,
 * en una única transacción. Si algo falla, la base de datos se queda como estaba, sin
 * diccionarios cargados a medias.
 */
@Service
public class CargadorDeDiccionarios {

    private final DiccionarioRepository diccionarios;
    private final PalabraRepository palabras;

    public CargadorDeDiccionarios(DiccionarioRepository diccionarios, PalabraRepository palabras) {
        this.diccionarios = diccionarios;
        this.palabras = palabras;
    }

    /** Carga todos los ficheros de diccionario que haya en el classpath, que se localizan solos. */
    @Transactional
    public List<ResultadoDeLaCarga> cargarTodos() {
        return cargar(ServiceLoader.load(FicheroDeDiccionario.class));
    }

    /** Carga exactamente esos ficheros. */
    @Transactional
    public List<ResultadoDeLaCarga> cargar(Iterable<FicheroDeDiccionario> ficheros) {
        Map<String, Map<String, List<String>>> contenido = leerTodos(ficheros);
        List<ResultadoDeLaCarga> resultados = new ArrayList<>();
        contenido.forEach((idioma, palabrasDelIdioma) -> resultados.add(cargarUno(idioma, palabrasDelIdioma)));
        return resultados;
    }

    private static Map<String, Map<String, List<String>>> leerTodos(Iterable<FicheroDeDiccionario> ficheros) {
        Map<String, Map<String, List<String>>> contenido = new LinkedHashMap<>();
        for (FicheroDeDiccionario fichero : ficheros) {
            String idioma = fichero.getIdioma();
            if (idioma == null || idioma.isBlank()) {
                throw new FicheroDeDiccionarioIncorrectoException(
                        "Hay un fichero de diccionario que no dice de qué idioma es: " + fichero.getClass().getName());
            }
            // La misma regla que la implementación de ficheros: juntar dos sería elegir a ciegas qué significado gana
            if (contenido.containsKey(idioma)) {
                throw new FicheroDeDiccionarioIncorrectoException("Hay más de un fichero de diccionario para el idioma " + idioma);
            }
            contenido.put(idioma, LectorDeFicherosDeDiccionario.leer(fichero));
        }
        return contenido;
    }

    private ResultadoDeLaCarga cargarUno(String idioma, Map<String, List<String>> palabrasDelFichero) {
        Diccionario diccionario = diccionarios.findByIdioma(idioma).orElseGet(() -> crearDiccionario(idioma));
        Set<String> yaEstan = palabras.findTextosByDiccionario(diccionario);

        List<Palabra> nuevas = new ArrayList<>();
        palabrasDelFichero.forEach((texto, significados) -> {
            if (!yaEstan.contains(texto)) {
                nuevas.add(crearPalabra(diccionario, texto, significados));
            }
        });
        palabras.saveAll(nuevas);
        return new ResultadoDeLaCarga(idioma, nuevas.size(), palabrasDelFichero.size() - nuevas.size());
    }

    private Diccionario crearDiccionario(String idioma) {
        Diccionario diccionario = new Diccionario();
        diccionario.setIdioma(idioma);
        return diccionarios.save(diccionario);
    }

    private static Palabra crearPalabra(Diccionario diccionario, String texto, List<String> significados) {
        Palabra palabra = new Palabra();
        palabra.setTexto(texto);
        palabra.setDiccionario(diccionario);
        significados.forEach(palabra::anadirSignificado);
        return palabra;
    }

}
