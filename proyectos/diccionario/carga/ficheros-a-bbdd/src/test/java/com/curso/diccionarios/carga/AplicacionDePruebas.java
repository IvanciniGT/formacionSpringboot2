package com.curso.diccionarios.carga;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.curso.diccionarios.impl.bbdd.entidades.Diccionario;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;

/**
 * Lo mínimo para probar la carga con Spring y JPA. Las entidades y los repositorios no
 * están en este paquete sino en el de la implementación de base de datos: hay que
 * decirle a Spring dónde buscarlos, igual que tendrá que hacerlo la aplicación.
 *
 * Arrancada entera (@SpringBootTest) lee este paquete, así que lleva el cargador y la
 * carga inicial, como cualquier aplicación que use este módulo. Las pruebas de
 * @DataJpaTest no leen componentes: en ellas solo está lo que importa cada una.
 */
@SpringBootApplication
@EntityScan(basePackageClasses = Diccionario.class)
@EnableJpaRepositories(basePackageClasses = DiccionarioRepository.class)
class AplicacionDePruebas {
}
