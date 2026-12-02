# diccionarios-impl-bbdd

Implementación de `diccionarios-api` que lee los diccionarios de una base de datos, con
JPA (Hibernate) y Spring Data.

Este módulo no decide qué base de datos se usa ni cómo se conecta: eso lo pone la
aplicación que lo use, con su driver y su configuración.

## Tablas

```
 diccionarios               palabras                          significados
 +----+-------------+       +----+------------+------------+  +----+-------------+-----------+
 | id | idioma (10) | 1---* | id | texto (50) | diccionario | 1---* | id | texto (255) | palabra |
 +----+-------------+       +----+------------+------------+  +----+-------------+-----------+
       único                 (diccionario, texto) único
```

Las longitudes están calculadas sobre los diccionarios de español e inglés:

| Columna | Lo más largo hoy | Tamaño |
|---|---|---|
| `diccionarios.idioma` | 3 (`ELF`) | 10, para variantes como `es-MX` |
| `palabras.texto` | 16 | 50 |
| `significados.texto` | 105 | 255 |

Con 100 en los significados no cabrían dos del diccionario de español.

Las tablas las crea Hibernate a partir de las entidades. Al pasar las pruebas deja el
SQL que usa en `target/bbdd/esquema.sql`, igual que `rest/api` deja su documento OpenAPI
en `target/openapi`: el código Java es la fuente y el SQL sale de él.

## Clases

```
com.curso.diccionarios.impl.bbdd
├── entidades/      Diccionario, Palabra, Significado          una fila de cada tabla, con @Data de Lombok
├── repositorios/   DiccionarioRepository, PalabraRepository   interfaces que implementa Spring Data
├── DiccionarioDesdeBBDD                                       implementan el API de diccionarios
└── SuministradorDeDiccionariosDesdeBBDD
```

Las entidades y los repositorios son el detalle de cómo se guarda; las dos clases de la
raíz son lo que este módulo ofrece. Las pruebas siguen la misma estructura.

`@Data` escribe `equals`, `hashCode` y `toString` con todos los campos. En las relaciones
entre palabra y significados se excluyen (`@ToString.Exclude`, `@EqualsAndHashCode.Exclude`):
cada una apunta a la otra, y recorrerlas no acabaría nunca.

`PalabraRepository` trae los significados en la misma consulta que la palabra
(`@EntityGraph`). Si los dejara para cuando alguien los pidiera, la conexión ya estaría
cerrada y fallaría.

## Cómo la usará una aplicación

`SuministradorDeDiccionariosDesdeBBDD` es un componente de Spring (`@Repository`): basta
con que la aplicación lea su paquete para que Spring lo cree y se lo entregue a quien pida
un `SuministradorDeDiccionarios`. `DiccionarioDesdeBBDD` no lo es: hay uno por idioma y lo
crea el suministrador.

Spring Boot solo busca componentes, entidades y repositorios en el paquete de la
aplicación. Como los de este módulo están en otro, hay que decírselo para cada cosa:

```java
@SpringBootApplication(scanBasePackageClasses = { Aplicacion.class, SuministradorDeDiccionariosDesdeBBDD.class })
@EntityScan(basePackageClasses = Diccionario.class)
@EnableJpaRepositories(basePackageClasses = DiccionarioRepository.class)
public class Aplicacion { ... }
```

Si la aplicación tiene además otro suministrador que sea componente, Spring no sabrá cuál
entregar y no arrancará hasta que se le diga con `@Qualifier`.

## Pruebas

Todas sobre H2 en memoria, con `@DataJpaTest`.

| Pruebas | Qué comprueban |
|---|---|
| `DiccionarioDesdeBBDDTest`, `SuministradorDeDiccionariosDesdeBBDDTest` | Las pruebas de contrato de `diccionarios-api`, las mismas que pasa la implementación de ficheros. Sin transacción de prueba, como se usará de verdad |
| `SuministradorComoComponenteDeSpringTest` | Que Spring encuentra el suministrador por su anotación y le inyecta los repositorios |
| `entidades/RequisitosDeLasTablasTest` | Longitudes, qué no se puede repetir, qué se borra con qué, y que el código de Lombok no entra en bucle |

`@Column(length = ...)` no comprueba nada en Java: solo dice cómo crear la columna. Un
significado demasiado largo se puede crear sin problema; quien lo rechaza es la base de
datos al guardarlo. Las pruebas de longitud lo comprueban así.
