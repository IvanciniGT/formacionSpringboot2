package com.curso.diccionarios.app.servidor.rest.bbdd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.curso.diccionarios.carga.CargadorDeDiccionarios;
import com.curso.diccionarios.impl.bbdd.SuministradorDeDiccionariosDesdeBBDD;
import com.curso.diccionarios.impl.bbdd.entidades.Diccionario;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.rest.impl.DiccionariosRestImplV1;

/**
 * El servidor REST de diccionarios, con los diccionarios en una base de datos.
 *
 * Es el mismo controlador que el del servidor de ficheros, sin tocar ni una línea: lo
 * único que cambia es qué componentes encuentra Spring. Aquí, el suministrador de base
 * de datos en vez del de ficheros, y el programa de carga, que al arrancar vuelca los
 * diccionarios de los ficheros en la base de datos.
 *
 * Spring solo busca en el paquete de esta clase. Todo lo demás está en otros paquetes
 * (y otros jar), y hay que decírselo para cada tipo de cosa:
 * <ul>
 * <li>componentes (el controlador, el suministrador, la carga): scanBasePackageClasses;</li>
 * <li>entidades de JPA: @EntityScan;</li>
 * <li>repositorios de Spring Data: @EnableJpaRepositories.</li>
 * </ul>
 * Se hace nombrando una clase de cada paquete y no escribiéndolo en un texto: si alguien
 * mueve una, esto deja de compilar en vez de dejar de funcionar en silencio.
 */
@SpringBootApplication(scanBasePackageClasses = { AplicacionServidor.class, DiccionariosRestImplV1.class,
        SuministradorDeDiccionariosDesdeBBDD.class, CargadorDeDiccionarios.class })
@EntityScan(basePackageClasses = Diccionario.class)
@EnableJpaRepositories(basePackageClasses = DiccionarioRepository.class)
public class AplicacionServidor {

    public static void main(String[] argumentos) {
        SpringApplication.run(AplicacionServidor.class, argumentos);
    }

}
