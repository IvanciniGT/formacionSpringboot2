package com.curso.diccionarios.impl.bbdd;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.curso.diccionarios.api.pruebas.PruebasDeContratoDeDiccionario;

import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;

/**
 * El diccionario sobre base de datos cumple el contrato de cualquier diccionario: las
 * mismas pruebas que pasa el de ficheros, sin cambiar ni una.
 *
 * @DataJpaTest arranca solo la parte de Spring que tiene que ver con JPA, sobre una H2
 * en memoria. Por defecto mete cada prueba en una transacción que deshace al acabar;
 * aquí se desactiva (NOT_SUPPORTED) para que el diccionario se use como se usará de
 * verdad, sin una transacción abierta por fuera. Con ella abierta, un significado que
 * no se hubiera cargado a tiempo se cargaría igual, y la prueba no lo notaría.
 */
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class DiccionarioDesdeBBDDTest extends PruebasDeContratoDeDiccionario {

    @Autowired
    private DiccionarioRepository diccionarios;

    @Autowired
    private PalabraRepository palabras;

    @Override
    protected com.curso.diccionarios.api.Diccionario crearDiccionario(String idioma, Map<String, List<String>> contenido) {
        BaseDeDatosDePruebas.cargar(Map.of(idioma, contenido), diccionarios, palabras);
        return new DiccionarioDesdeBBDD(diccionarios.findByIdioma(idioma).orElseThrow(), palabras);
    }

}
