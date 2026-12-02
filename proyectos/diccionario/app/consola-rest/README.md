# diccionarios-app-consola-rest

La aplicación de consola que busca palabras en diccionarios, pidiéndoselas a un servidor
REST de diccionarios.

Es la versión 2 del plan: la misma consola que la de ficheros, con la misma lógica, la
misma interfaz y los mismos mensajes. Lo único distinto es de dónde salen los
diccionarios. Ya no los lleva dentro: los tiene el servidor, y actualizar un diccionario
ya no obliga a reinstalar nada en la máquina de cada usuario.

## Qué piezas lleva

| Pieza | Implementación | Quién la elige |
|---|---|---|
| Entrada del usuario | `EntradaPorLineaDeComandos`, de `diccionarios-ui-impl-consola` | `FactoriaDeEntradaDelUsuario` |
| Salida al usuario | `SalidaPorConsola`, de `diccionarios-ui-impl-consola` | `FactoriaDeSalidaAlUsuario` |
| Suministrador de diccionarios | `SuministradorDeDiccionariosDesdeRest`, de `diccionarios-impl-rest` | `FactoriaDeSuministradorDeDiccionarios` |
| Lógica | La de `diccionarios-logica-impl` | `FactoriaDeLogica`, que la localiza en el classpath |

Frente a la consola de ficheros cambian `FactoriaDeSuministradorDeDiccionarios` y el
`pom.xml`. Las demás clases son copias exactas, solo con otro paquete.

## Qué servidor usa

El de la variable de entorno `DICCIONARIOS_URL`. Si no está, el de la propia máquina:
`http://localhost:8080`, que es donde escuchan por defecto los dos servidores de
diccionarios (`app/servidor-rest-ficheros` y `app/servidor-rest-bbdd`).

```
DICCIONARIOS_URL=http://otra-maquina:8080 app/consola-rest/buscarPalabra melón ES
```

Tiene que ser una dirección `http` o `https` (con el `http://` delante). Si no lo es, la
aplicación no arranca y dice por qué.

## Cómo se usa

Igual que la de ficheros, con los mismos mensajes:

```
buscarPalabra <palabra> <código de idioma>
```

Y uno más que solo puede pasar aquí:

```
$ buscarPalabra melón ES
Algo ha fallado y no es culpa tuya: no se han podido consultar los diccionarios (No hay respuesta
del servidor de diccionarios en http://localhost:8080. ¿Está arrancado?)
Vuelve a intentarlo y, si se repite, contacta con soporte.
```

## Cómo lanzarla

Primero, un servidor de diccionarios arrancado (ver el README de cualquiera de los dos).
Luego, desde la carpeta raíz del proyecto (`diccionario/`):

```
./mvnw package
app/consola-rest/buscarPalabra melón ES                (Linux y macOS)
app\consola-rest\buscarPalabra.cmd melón ES            (Windows)
```

O, mientras se desarrolla:

```
./mvnw -q package exec:java -pl app/consola-rest -am -DskipTests -Dexec.args="melón ES"
```

Igual que en la consola de ficheros, el jar busca sus piezas en `target/lib`.

## Pruebas

De **sistema**: la consola entera, sin dobles de prueba, preguntando por HTTP a un
servidor de diccionarios de verdad que la propia prueba arranca en un puerto libre, con
los diccionarios reales. No dependen de que haya un servidor arrancado.

Comprueban los cuatro casos de uso, con los mismos mensajes que la consola de ficheros,
y dos casos propios de ir por HTTP: el servidor parado y la dirección mal escrita.
