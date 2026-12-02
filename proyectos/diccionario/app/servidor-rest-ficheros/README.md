# diccionarios-app-servidor-rest-ficheros

El servidor REST de diccionarios, con los diccionarios guardados en ficheros.

Igual que la aplicación de consola, este proyecto es un **ensamblado**: no tiene lógica
propia. Junta las piezas y las arranca con Spring Boot.

## Qué piezas lleva

| Pieza | Proyecto | Quién la elige |
|---|---|---|
| Contrato REST (rutas, DTO y documentación OpenAPI) | `diccionarios-rest-api` | El `pom.xml` |
| Controlador y gestión de errores | `diccionarios-rest-impl` | `AplicacionServidor`, que le dice a Spring que lea su paquete |
| Suministrador de diccionarios | `SuministradorDeDiccionariosDesdeFicheros`, de `diccionarios-impl-ficheros` | `SuministradorDeDiccionariosConfiguration`, con un `@Bean` |
| Diccionarios | `diccionarios-datos-espanol`, `diccionarios-datos-ingles` | El `pom.xml`: se localizan solos |
| Servidor web y documentación | Spring Boot (Tomcat) y springdoc | El `pom.xml` |

`SuministradorDeDiccionariosConfiguration` es el único sitio donde se nombra el
suministrador concreto. El controlador lo pide por su interfaz y Spring le entrega este.

## Cómo lanzarlo

Todos los comandos se ejecutan **desde la carpeta raíz del proyecto** (`diccionario/`).

### Ya empaquetado

```
./mvnw package
app/servidor-rest-ficheros/arrancarServidor                (Linux y macOS)
app\servidor-rest-ficheros\arrancarServidor.cmd            (Windows)
```

Los dos scripts solo hacen esto, que también se puede escribir a mano:

```
java -jar app/servidor-rest-ficheros/target/diccionarios-app-servidor-rest-ficheros-1.0.0.jar
```

El jar lleva dentro todas las piezas: se puede copiar solo a otra máquina con Java 17
o posterior.

Para cambiar el puerto (por defecto, el 8080):

```
java -jar app/servidor-rest-ficheros/target/diccionarios-app-servidor-rest-ficheros-1.0.0.jar --server.port=9090
```

### Mientras se desarrolla: con Maven

```
./mvnw -pl app/servidor-rest-ficheros -am package spring-boot:run -DskipTests
```

`-pl` elige este proyecto y `-am` construye también los que necesita. El plugin de
Spring Boot está desactivado en todos los demás módulos, así que solo arranca este.

El servidor se para con `Ctrl+C`.

## Qué atiende

| Petición | Respuesta |
|---|---|
| `GET /api/v1/diccionarios` | 200 con los diccionarios que hay |
| `GET /api/v1/diccionarios/ES` | 200: hay diccionario de español |
| `GET /api/v1/diccionarios/ELF` | 404 con código `IDIOMA_NO_SOPORTADO` |
| `GET /api/v1/diccionarios/ES/palabras/melón` | 200 con sus significados |
| `GET /api/v1/diccionarios/EN/palabras/melón` | 404 con código `PALABRA_NO_ENCONTRADA` |
| Cualquier fallo al consultar los diccionarios | 500 con código `ERROR_INTERNO` |

Desde la terminal:

```
curl http://localhost:8080/api/v1/diccionarios/ES/palabras/mel%C3%B3n
```

La `ó` va codificada (`%C3%B3`) porque en una URL solo pueden ir letras sin acento;
el navegador lo hace solo.

### Documentación

- **Swagger**, para probar el API desde el navegador: http://localhost:8080/swagger-ui.html
- **Documento OpenAPI**, para generar clientes: http://localhost:8080/v3/api-docs

## Pruebas

El servicio REST se prueba en tres niveles, de lo más pequeño a lo más grande:

| Nivel | Qué prueba | Dónde | Con qué |
|---|---|---|---|
| **Unitarias** | El controlador y la gestión de errores, solos | `rest/impl` | JUnit y Mockito, sin Spring |
| **Integración** | La comunicación entre el servidor HTTP y el controlador | `rest/impl` | Tomcat de verdad, suministrador simulado con `@MockitoBean` |
| **Sistema** | El servidor entero, con sus diccionarios de verdad | Aquí | Cucumber |

### Pruebas de sistema con Cucumber

Están escritas en Gherkin, en castellano, y son las mismas para todos los servidores
de diccionarios, así que no están aquí sino en `rest/pruebas-de-sistema`:

- `consulta_de_diccionarios.feature`: los casos de uso de la consulta.
- `documentacion_del_api.feature`: que la documentación está publicada.
- `PasosDelServicioDeDiccionarios.java`: el método que ejecuta cada frase.

Lo único de este proyecto es cómo arrancar el servidor para ellas
(`sistema/ConfiguracionDeCucumberConSpring.java`). Cucumber lo arranca una vez, en un
puerto libre, y lanza todos los escenarios contra él.

Se ejecutan con el resto de pruebas en cada `./mvnw package`. Para lanzar solo estas:

```
./mvnw -pl app/servidor-rest-ficheros -am package -Dtest=PruebasDeSistemaTest -Dsurefire.failIfNoSpecifiedTests=false -Djacoco.skip=true
```

(`-Djacoco.skip=true` porque, sin el resto de pruebas, la cobertura no llega al mínimo.)

Cada ejecución deja un **informe en HTML** con todos los escenarios y su resultado en
`app/servidor-rest-ficheros/target/cucumber/informe.html`.

### Prueba de arranque

`ArranqueDelServidorTest` arranca el servidor por su `main`, igual que `java -jar`, y
comprueba que contesta. Las pruebas de sistema arrancan la aplicación a través de
Spring y no pasan por el `main`.
