# diccionarios-carga-ficheros-a-bbdd

El programa de carga: vuelca en la base de datos los diccionarios que hay en ficheros.

Lee con el lector de `diccionarios-impl-ficheros` (el mismo, con las mismas reglas) y
escribe con las entidades y los repositorios de `diccionarios-impl-bbdd`.

No es una aplicación: son dos componentes que una aplicación incorpora con solo leer su
paquete.

| Componente | Qué hace |
|---|---|
| `CargadorDeDiccionarios` (`@Service`) | La carga en sí |
| `CargaInicialDeDiccionarios` | La lanza al arrancar la aplicación, antes de que atienda ninguna petición |

## Carga al arrancar

`CargaInicialDeDiccionarios` carga todos los diccionarios del classpath justo después de
que Spring cree los componentes y **antes** de que abra el puerto HTTP. Si lo hiciera
después (con un `ApplicationRunner`), mientras durase la carga una aplicación web
contestaría que no hay diccionarios. Si la carga falla, la aplicación no arranca.

Deja en el registro lo que ha hecho:

```
Diccionario ES cargado: 6447 palabras nuevas, 0 que ya estaban
Diccionario EN cargado: 5112 palabras nuevas, 0 que ya estaban
```

Como los dos componentes van en el mismo paquete, una aplicación que lea este paquete
carga siempre al arrancar. Una que quisiera el cargador pero no la carga automática
tendría que importar solo `CargadorDeDiccionarios` en vez de leer el paquete.

## Cómo carga

- **Encuentra los ficheros solo.** `cargarTodos()` carga todos los diccionarios que haya
  en el classpath, igual que los encuentra la implementación de ficheros. `cargar(...)`
  carga exactamente los que se le pasen.
- **Es idempotente.** Una palabra que ya está en su diccionario se deja como está; solo
  se añaden las que faltan. Cargar dos veces lo mismo deja la base de datos igual que
  cargarlo una, y cargar una versión nueva de un diccionario añade sus palabras nuevas.
  Una palabra que ya estaba no se actualiza aunque sus significados hayan cambiado.
- **Es todo o nada.** Primero lee y comprueba todos los ficheros, y solo entonces
  escribe, en una única transacción. Si un fichero está mal formado, o algo no cabe en la
  base de datos, no se carga nada.
- **Rechaza dos ficheros del mismo idioma**, como la implementación de ficheros.

Devuelve, por cada diccionario, cuántas palabras ha añadido y cuántas ya estaban.

## Cómo la usa una aplicación

Sus entidades y repositorios están en los paquetes de `diccionarios-impl-bbdd`, y el
cargador en `com.curso.diccionarios.carga`. La aplicación tiene que decirle a Spring que
busque en los tres:

```java
@SpringBootApplication(scanBasePackageClasses = { Aplicacion.class, CargadorDeDiccionarios.class })
@EntityScan(basePackageClasses = Diccionario.class)
@EnableJpaRepositories(basePackageClasses = DiccionarioRepository.class)
```

## Pruebas

Sobre H2 en memoria.

| Pruebas | Qué comprueban |
|---|---|
| `CargadorDeDiccionariosTest` | La carga con ficheros escritos en la prueba: que carga todo, que es idempotente, que solo añade lo que falta, y que si algo falla no deja nada a medias |
| `CargaInicialDeDiccionariosTest` | Que al arrancar la aplicación los diccionarios ya están cargados, sin que nadie llame a nada |
| `CargaAntesDeAtenderTest` | Que en una aplicación web, cuando se abre el puerto, la carga ya ha terminado |
| `CargaDeLosDiccionariosRealesTest` | La carga de los diccionarios de verdad (español e inglés): que caben enteros en las columnas y que la base de datos devuelve lo mismo que los ficheros |

Lo cargado se comprueba leyéndolo por el API de diccionarios, con el suministrador de
base de datos: lo que importa es que luego se lea lo que había en los ficheros.
