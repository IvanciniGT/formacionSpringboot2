# diccionarios-ui-impl-angular

El frontal web de los diccionarios. Hace lo mismo que la aplicación de consola, pero en
el navegador y preguntando al **servicio REST** en vez de a los diccionarios directamente.

No es un módulo Maven: es un proyecto Angular 21 que solo depende del backend a través de
su contrato OpenAPI.

## Cómo se corresponde con el backend

Las piezas están cortadas igual que las de la consola, para que se vea que la arquitectura
no depende de la tecnología:

| Aquí (Angular) | En el backend (Java) | Qué hace |
|---|---|---|
| `contrato/api-diccionarios.d.ts` | `DiccionariosRestApi` y sus DTO | Los tipos del contrato. **Generados**, no escritos a mano |
| `servicio/ClienteDeDiccionarios` | — | Una función por operación del contrato; HTTP y nada más |
| `logica/BuscadorDePalabras` | `LogicaDeBusquedaEnDiccionarios` | Convierte cada respuesta en un `Resultado` |
| `logica/Resultado` | `SalidaAlUsuario` | Los 5 casos posibles: significados, palabra no encontrada, idioma no soportado, uso incorrecto, error inesperado |
| `busqueda/ResultadoDeBusqueda` | `SalidaPorConsola` | Cuenta el resultado, con los mismos textos |
| `busqueda/PaginaDeBusqueda` | `EntradaPorLineaDeComandos` | Recoge qué quiere buscar el usuario |

Dos decisiones que conviene saber:

- **Un 404 se interpreta por su `codigo`, no por el número.** El contrato dice que un 404
  puede ser «no hay diccionario» o «la palabra no está». Un 404 sin el `Error` del contrato
  (una ruta mal escrita, un proxy) es un error inesperado: no se le dice al usuario que una
  palabra no existe sin que el servicio lo haya dicho.
- **La búsqueda vive en la URL**: `/?idioma=ES&palabra=melón`. Buscar es navegar, así que
  una búsqueda se puede enlazar, recargar y deshacer con el botón de atrás.

## El contrato: los tipos salen del OpenAPI

Los tipos de TypeScript los genera `openapi-typescript` a partir del documento OpenAPI
que deja el backend en `rest/api/target/openapi/openapi.json` al hacer `./mvnw package`.
Es el mismo DRY que el de las anotaciones: el contrato se escribe una vez, en Java, y todo
lo demás sale de él.

```
npm run contrato              # regenera los tipos
npm run contrato:comprobar    # falla si los tipos no coinciden con el openapi.json
```

Si el contrato cambia y los tipos se regeneran, lo que ya no encaje deja de compilar.

## Cómo lanzarlo

La primera vez, `npm install`.

Con el servidor REST arrancado en el 8080 (ver `app/servidor-rest-ficheros`):

```
npm start
```

y abrir http://localhost:4200.

`ng serve` reenvía todo lo que empieza por `/api` al 8080 (`proxy.conf.json`). Para el
navegador, frontal y servicio están en el mismo servidor, que es lo que dice el contrato
(`servers: "/"`): así el backend no necesita CORS.

Si el backend está parado, la página lo dice y deja reintentar. Con `ng serve` aparece como
«HTTP 500», porque es lo que contesta su proxy cuando no llega al backend.

## Pruebas

```
npm test                      # en modo vigilancia
npx ng test --watch=false     # una sola vez
```

Son de Vitest, en Dado / Cuando / Entonces, y no necesitan el backend: el servicio REST se
simula con `HttpTestingController` y se le contesta a mano a cada petición.

| Qué | Dónde |
|---|---|
| Rutas y codificación de las URL (`melón` → `mel%C3%B3n`, `km/h` → `km%2Fh`) | `cliente-de-diccionarios.spec.ts` |
| Cada respuesta del servicio, en su `Resultado` | `buscador-de-palabras.spec.ts` |
| Los textos de cada caso | `resultado-de-busqueda.spec.ts` |
| La página entera, con el router de verdad | `pagina-de-busqueda.spec.ts` |

## Lo que queda por decidir

- **Despliegue.** Hoy solo funciona con `ng serve`. Para producción, `npm run build` deja
  estáticos en `dist/`, y hay que servirlos en el mismo origen que `/api`: con un nginx
  que haga de proxy, con un Ingress en el clúster, o copiándolos a `static/` del jar de
  Spring Boot.
- **«.» y «..» no se pueden buscar.** La palabra va en la ruta, y el navegador quita esos
  segmentos antes de enviar la petición. El frontal no los envía y avisa. Si importa, el
  arreglo está en el contrato: pasar la palabra como parámetro (`?palabra=`).
