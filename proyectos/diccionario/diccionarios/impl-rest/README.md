# diccionarios-impl-rest

Implementación de `diccionarios-api` que pide los diccionarios por HTTP a un servidor
REST de diccionarios (cualquiera de los dos: el de ficheros o el de base de datos).

Es la pieza `impl-rest` del plan del día 2: con ella, una aplicación que ya funcionaba
con diccionarios locales pasa a usar los del servidor cambiando solo qué suministrador
crea. Quien la usa no nota la diferencia: es el mismo API, y cumple las mismas pruebas
de contrato que las implementaciones de ficheros y de base de datos.

## Cómo se usa

```java
SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosDesdeRest("http://localhost:8080");
```

La dirección es la del servidor, sin ruta. Las rutas las pone el propio contrato REST
(`diccionarios-rest-api`), y las respuestas se leen con sus mismos DTO: si el contrato
cambia, el cliente cambia con él.

Al crearlo no contacta con el servidor. Solo comprueba que la dirección sea una dirección
`http` o `https` válida, y si no lo es, la rechaza en ese momento diciendo qué espera.

## Qué hace con cada respuesta

| Lo que contesta el servidor | Lo que devuelve |
|---|---|
| 200 | Lo pedido |
| 404 con el error del contrato (`IDIOMA_NO_SOPORTADO`, `PALABRA_NO_ENCONTRADA`) | «No está»: `false` u `Optional` vacío |
| 404 sin el error del contrato | Excepción: la dirección no es la de un servidor de diccionarios |
| 500, o una respuesta que no cumple el contrato | Excepción |
| Nada (servidor parado, o tarda más de 10 segundos) | Excepción: «No hay respuesta… ¿Está arrancado?» |

La excepción es `ServidorDeDiccionariosNoDisponibleException`. Lo importante es lo que
**no** hace: no convierte un fallo en «no hay diccionario» o «esa palabra no existe».
Eso sería mentir al usuario.

Distinguir el 404 del contrato del de una ruta que no existe es lo que evita que una
dirección mal configurada se lea como «no tenemos diccionario de español».

## Pruebas

Todas contra un servidor de verdad, arrancado en la prueba en un puerto libre, con el
mismo controlador que el servidor real (`diccionarios-rest-impl`) y unos diccionarios que
pone cada prueba.

| Pruebas | Qué comprueban |
|---|---|
| `DiccionarioDesdeRestTest`, `SuministradorDeDiccionariosDesdeRestTest` | Las pruebas de contrato de `diccionarios-api`: las mismas 37 que pasan las implementaciones de ficheros y de base de datos |
| `ServidorQueNoContestaComoDebeTest` | Lo propio de ir por HTTP: servidor caído, errores 500, direcciones mal escritas o equivocadas, y respuestas fuera del contrato |
