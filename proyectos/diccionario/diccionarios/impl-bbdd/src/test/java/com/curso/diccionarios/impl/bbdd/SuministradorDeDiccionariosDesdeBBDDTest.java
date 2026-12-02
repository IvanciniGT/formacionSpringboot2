package com.curso.diccionarios.impl.bbdd;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.api.pruebas.PruebasDeContratoDeSuministradorDeDiccionarios;

import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;

/**
 * El suministrador sobre base de datos cumple el contrato de cualquier suministrador.
 * Sin transacción de prueba, por lo mismo que en {@link DiccionarioDesdeBBDDTest}.
 */
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SuministradorDeDiccionariosDesdeBBDDTest extends PruebasDeContratoDeSuministradorDeDiccionarios {

    @Autowired
    private DiccionarioRepository diccionarios;

    @Autowired
    private PalabraRepository palabras;

    @Override
    protected SuministradorDeDiccionarios crearSuministrador(Map<String, Map<String, List<String>>> contenido) {
        BaseDeDatosDePruebas.cargar(contenido, diccionarios, palabras);
        return new SuministradorDeDiccionariosDesdeBBDD(diccionarios, palabras);
    }

}
