package com.curso.diccionarios.rest.impl;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lo mínimo para arrancar un servidor web con el controlador y su gestión de errores,
 * que están en este mismo paquete y Spring encuentra solo.
 *
 * Solo existe para las pruebas de integración. No da ningún suministrador de
 * diccionarios: ese lo pone cada prueba, simulado.
 */
@SpringBootApplication
class ServidorDePruebas {
}
