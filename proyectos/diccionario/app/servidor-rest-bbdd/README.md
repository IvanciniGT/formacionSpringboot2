# diccionarios-app-servidor-rest-bbdd

El servidor REST de diccionarios, con los diccionarios en una base de datos.

Es la versión 3 del plan: el mismo contrato REST y el mismo controlador que el servidor
de ficheros, **sin cambiar ni una línea**. Lo único distinto es este ensamblado: qué hay
detrás del controlador.

## Qué piezas lleva

| Pieza | Proyecto | Quién la elige |
|---|---|---|
| Contrato REST | `diccionarios-rest-api` | El `pom.xml` |
| Controlador y gestión de errores | `diccionarios-rest-impl` | `AplicacionServidor`, que le dice a Spring que lea su paquete |
| Suministrador de diccionarios | `SuministradorDeDiccionariosDesdeBBDD`, de `diccionarios-impl-bbdd` | `AplicacionServidor`, igual: es un componente (`@Repository`) |
| Programa de carga, y su carga al arrancar | `diccionarios-carga-ficheros-a-bbdd` | `AplicacionServidor`, igual: son componentes |
| Lo que se carga | `diccionarios-datos-espanol`, `diccionarios-datos-ingles` | El `pom.xml`: se localizan solos |
| Base de datos | H2 en memoria | `application.properties` |

Frente al servidor de ficheros no hay ningún `@Bean`: todas las piezas propias son
componentes, y `AplicacionServidor` solo dice en qué paquetes buscarlas, y dónde están
las entidades (`@EntityScan`) y los repositorios (`@EnableJpaRepositories`).

## Carga al arrancar

La base de datos es una H2 en memoria: empieza vacía en cada arranque. Antes de atender
ninguna petición, el programa de carga vuelca en ella los diccionarios de los ficheros
(unas 11.500 palabras, un par de segundos) y lo deja en el registro:

```
Diccionario ES cargado: 6447 palabras nuevas, 0 que ya estaban
Diccionario EN cargado: 5112 palabras nuevas, 0 que ya estaban
```

Esta aplicación no tiene que hacer nada para que ocurra: le basta con leer el paquete
del programa de carga, que trae su propia carga al arrancar. Cómo y cuándo carga está
explicado (y probado) en `carga/ficheros-a-bbdd`.

## Cómo lanzarlo

Desde la carpeta raíz del proyecto (`diccionario/`):

```
./mvnw package
app/servidor-rest-bbdd/arrancarServidor                (Linux y macOS)
app\servidor-rest-bbdd\arrancarServidor.cmd            (Windows)
```

Los dos scripts solo hacen esto, que también se puede escribir a mano:

```
java -jar app/servidor-rest-bbdd/target/diccionarios-app-servidor-rest-bbdd-1.0.0.jar
```

O, mientras se desarrolla:

```
./mvnw -pl app/servidor-rest-bbdd -am package spring-boot:run -DskipTests
```

Escucha en el 8080, como el de ficheros: para tener los dos a la vez, a uno hay que
darle otro puerto (`--server.port=9090`).

Atiende exactamente lo mismo que el servidor de ficheros (ver su README). Además:

- **Consola de H2**, para ver las tablas desde el navegador: http://localhost:8080/h2-console
  con JDBC URL `jdbc:h2:mem:diccionarios`, usuario `sa` y sin contraseña. Solo acepta
  conexiones desde la propia máquina.

## Pruebas

| Pruebas | Qué comprueban |
|---|---|
| `sistema/PruebasDeSistemaTest` | Los escenarios de Cucumber de `rest/pruebas-de-sistema`: **los mismos** que pasa el servidor de ficheros |
| `ArranqueDelServidorTest` | Que arranca por su `main`, carga y contesta |

Que los mismos escenarios pasen contra los dos servidores es la prueba de que cambiar
los ficheros por una base de datos no ha cambiado lo que ve quien usa el servicio.

El informe de los escenarios queda en `app/servidor-rest-bbdd/target/cucumber/informe.html`.
