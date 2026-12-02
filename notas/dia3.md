
Para la impl a BBDD.... cómo lo vamos a hacer:
- JPA: Java Persistence API, nos permite mapear nuestras entidades a tablas de BBDD y realizar operaciones CRUD de manera sencilla.
- Spring tiene soporte para JPA extendid: springboot jpa data starter

Lo que hacemos es definir una clase java normal... como si fuera un DTO: Entity... pero son clases sin lógic, solo datos.
La clase se vincula a una tabla de BBDD, y cada propiedad/atributo de la clase a una columna dentro de esa tabla.
@Entity
@Table(name = "nombre_de_la_tabla")
@Column(name = "nombre_de_la_columna")
@Id
....

Podemos incluso pedir que se nos genere el script SQL para la creación de las tablas!
AUTOMATIZACION... lo cual tiene su gracia, cuál es la principal?

API JAVA del controlador -> openapi.yaml / openapi.json    <--- Qué principio estamos aplicando aquí? DRY (Don't Repeat Yourself)
Clases Java (Entidades) -> sql (generación automática de tablas) DRY!

Diccionarios
    idioma: es / en...

Palabras
    texto: "melón"

Significados
    texto: "fruta redonda y dulce"

 +--------------+           +-----------------------+         +------------------------+
 | Diccionarios |           | Palabras              |         | Significados           |
 +--------------+  ---<     +-----------------------+  ----<  +------------------------+  
 | ID | idioma  |           | ID | texto |IdiomaId  |         | ID | texto | PalabraId |
 +--------------+           +-----------------------+         +------------------------+

No compensa quitar la tabla diccionarios:
    1º. A veces solo quiero consultar los diccionarios disponibles:
        SELECT DISTINCT idioma from palabras;           SIN SENTIDO! DISTINCT <- ORDER BY

    2. A las BBDD les gusta hacer los joins por Números!

    3. Y si el día de mañan quiero poner más campos en un diccionario?
    - ES-GRANDE
    - ES-PEQUEÑO
    - Nombre humano
  
```java
public class Diccionario {
     public Long id;
     public String idioma;
     //private List<Palabra> palabras; Quizás esta no me interesa
}

public class Palabra {
     public Long id;
     public String texto;
     public Diccionario diccionario;
     public List<Significado> significados;
}

// Lombok... DECLARATIVO
//@Getter // Quiero getters en todos los campos de la clase
//@Setter // Quiero setters en todos los campos de la clase
//@AllArgsConstructor // Quiero un constructor con todos los campos de la clase
//@ToString // Quiero un método toString generado automáticamente
@Data
@Entity // Esto es una entidad persisteble en BBDD
@Table(name = "significados") // Nombre de la tabla en la BBDD
// De qué BBDD? En la que hay... no es mi problema: SoC
public class Significado {

     @Id // Primary Key
     @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment en la BBDD
     private Long id;

     @Column(name = "texto", length = 100, nullable = false) // Columna de texto con máximo 100 caracteres y no nula
     // ^^ CODIGO EN LENGUAJE DECLARATIVO.. que se transformará en CODIGO IMPERATIVO :
     // length = 100 -> 
     // if(text.length() > 100) throw new IllegalArgumentException("El texto no puede tener más de 100 caracteres");
     // ESTE CODIGO VA A EXISTIR EN TIEMPO DE EJECUCION
     private String texto;

     @ManyToOne
     @JoinColumn(name = "palabra_id", nullable = false)
     private Palabra palabra;
}
```

Cual sería una prueba buena para eso?
Dado            Context
Cuando          Action
Entonces       Outcome  / Comprobación

Dado un texto de 100 caracteres, cuando creo un significado con ese texto, entonces se crea correctamente el significado.

Dado un texto de 101 caracteres, cuando creo un significado con ese texto, entonces se lanza una excepción indicando que el texto no puede tener más de 100 caracteres.

QUE TAL OS SENTIS HACIENDO ESTA PRUEBA???? ESTAMOS HACIENDO EL IMBECIL!

YO ME SIENTO IMBECIL! Pero el problema es otro! El problema cuándo estoy haciendo la prueba!
Cuándo estoy creando la prueba? Cuando ya tebngo el código.


Dado un texto de 100 caracteres, cuando creo una palabra con ese texto, entonces se crea correctamente la palabra.
Dado un texto de 101 caracteres, cuando creo una palabra con ese texto, entonces se lanza una excepción indicando que el texto no puede tener más de 100 caracteres.

QUE ACABAMOS DE HACER? DEFINIR EL REQUISITO!

TIENE MUCHO SENTIDO DEFINIR LAS PRUEBAS DE ANTEMANO! Y eso no es TDD. Es sentido común.
TDD es otra cosa!
Y ahora que hago? Escribo la clase:

```java
@Data
@Entity
@Table(name = "palabras")
public class Palabra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment en la BBDD
    private Long id;
    @Column(name = "texto", length = 100, nullable = false)
    private String texto;
    @OneToMany(mappedBy = "palabra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Significado> significados;
````


Esto dará lugar a un SQL:
```sql
CREATE TABLE significados (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    texto VARCHAR(100) NOT NULL
);
```



public class Significado {
     private Long id;
     private String texto;
     //private Palabra palabra; // Quizás esta no me interesa

    public Significado(Long id, String texto) {
        this.setId(id);
        this.setTexto(texto);
    }

     public Long getId(){
        return id;
     }

     public String getTexto(){
        return texto;
     }

     public void setId(Long id){
        this.id = id;
     }

     public void setTexto(String texto){
        this.texto = texto;
     }
}


// DIA 1
public class Significado {
     public Long id;
     public String texto;
     public Significado(Long id, String texto) {
         this.id = id;
         this.texto = texto;
     }
}
// NO ES BUENA PRACTICA. ES CIEERTO.. pero se debe a una definiciencia de java

//DIAS 2-100-.... la uso:

Significado s = new Significado(1L, "fruta redonda y dulce");
System.out.println(s.texto);
s.texto = "fruta redonda y dulce";

// DIA 101: Quiero limitar el tamaño del texto de un significado
// Es meter un IF... Donde hay hueco en mi clase para poner el IF? NO LO HAY  = CAGADA DE JAVA! En cualquier otro lenguaje del mundo SI LO HAY (JS, TS, C#, PYTHON...)
public class Significado {
    public Long id;
    private String texto;
    public Significado(Long id, String texto) {
        this.id = id;
        this.setTexto(texto);
    }
    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        if (texto != null && texto.length() > 100) {
            throw new IllegalArgumentException("El texto no puede tener más de 100 caracteres");
        }
        this.texto = texto;
    }
}
// DIA 102? 300 compañeros Kalashnikov en mano que su codigo no compila!
// PAra evitar esto, me dicen en JAVA: BUENA PRACTICA. Desde el día 1 monta getters y setters, para que sie el día 101 quieroes meter lógica, tendgas el hueco sin joder a nadie...
/// EIN???? EN SEIO
/// // En cualquier otro lenguaje existe el concepoto de PROPERTY:
```

```python
# Dia 1
class Significado:
    def __init__(self, id, texto):
        self.id = id
        self.texto = texto
#Dia 1-100
s=new Significado(1, "fruta redonda y dulce")
print(s.texto)
s.texto = "fruta redonda y dulce"

# DIA 101: Limitar el tamaño del texto

class Significado:
    def __init__(self, id, texto):
        self.id = id
        self._texto = texto

    @property
    def texto(self):
        return self._texto

    @texto.setter
    def texto(self, value):
        if value is not None and len(value) > 100:
            raise ValueError("El texto no puede tener más de 100 caracteres")
        self._texto = value

# Dia 102: 
s = Significado(1, "fruta redonda y dulce")
print(s.texto)
s.texto = "fruta redonda y dulce"

```

```csharp
## Dia 101
public class Significado {
    public Long id;
    private String texto { get; set (value) {
        if (value != null && value.Length > 100) {
            throw new ArgumentException("El texto no puede tener más de 100 caracteres");
        }
    }
     }

     public Significado(Long id, String texto) {
         this.id = id;
         this.texto = texto;
     }
}
```



Asi montamos las Entidades.
Qué nos falta?

Palabra p = new Palabra(1L, "manzana");

Esto crea la palabra en la BBDD? NO
Y quiero que ocurra? NO SE.. puede que si o puede que no... depende.. quizás es un dato temporal que esta en memoria y no necesita persistirse inmediatamente.

Una cosa es la palabra y otra cosa la ACCION DE PERSISTIRLA EN LA BBDD.
O de BORRARLA de la BBDD.
O de EDITARLA en la BBDD.

    save(Palabra p)
    delete(Palabra p)
    findById(Long id)
    findAll()
    findByTexto(String texto)
    findByTextoIgnoreCase(String texto)

ME FALTAN FUNCIONES para operar las palabras sobre la BBDD.

Vamos a crear un componente para albergar todas estas funciones: REPOSITORY

De hecho spring tiene su propia anotacion derivada de @Component: @Repository, que se utiliza específicamente para marcar los componentes que interactúan con la base de datos.

Vamos a crear ese Repository? NO
Que lo cree Spring!

```java
import org.springframework.data.jpa.repository.JpaRepository;
    public interface PalabraRepository extends JpaRepository<Palabra, Long> { // Para gestionar palabras, cuyos ids son de tipo Long (ein? Otra vez? SI TIO QUE ASCO!!! NOS TOCA REPETIR!)

    //public Optional<Palabra> getById(Long id);
    //public Optional<Palabra> getByTexto(String texto);
    // La realidad es que esas funciones YA ESTAN DEFINIDAS EN JPA Repository, no hace falta declararlas manualmente.
    // JPA Repository me da ya como 40 funciones.. para el CRUD típico.

}
```

Ahora... esto es una interfaz!
Tendremos que crea la clase no?
La que al final le dé cuerpo a esos métodos.. y haga las queries a la BBDD.
Pero eso lo va a hacer Spring.
Spring crea la clase.. no yo .. que curre!

Lo que puedo en esa interfaz es definir funciones extra.. y si uso una nomenclatura ESTANDARIZADA QUE ME OFRECE / DEFINE JPA, Spring será capaz de implementarlas automáticamente.

```java
public interface PalabraRepository extends JpaRepository<Palabra, Long> { // Para gestionar palabras, cuyos ids son de tipo Long (ein? Otra vez? SI TIO QUE ASCO!!! NOS TOCA REPETIR!)
    // Podemos definir funciones extra siguiendo la nomenclatura de JPA
    // Por ejemplo, buscar palabras por texto ignorando mayúsculas/minúsculas
    List<Palabra> findByTextoIgnoreCase(String texto);
    // Que el id sea mayor que 5:
    List<Palabra> findByIdGreaterThan(Long id);
    // Que sea menor que 4
    List<Palabra> findByIdLessThan(Long id);
    // ue esté en un rango
    List<Palabra> findByIdBetween(Long start, Long end);
    // Que el texto contenga una subcadena
    List<Palabra> findByTextoContaining(String subcadena);
    // Que el texto empiece con una subcadena
    List<Palabra> findByTextoStartingWith(String subcadena);
    // Que el texto termine con una subcadena
    List<Palabra> findByTextoEndingWith(String subcadena);
    // Que el texto sea igual a una subcadena ignorando mayúsculas/minúsculas
    List<Palabra> findByTextoIgnoreCase(String subcadena);
                  //    ^^^^^
                  //.   Nombre del campo.... El resto es según especificación de JPA
    
}
```
Spring implementa en automático todas estas funciones siguiendo la nomenclatura de JPA, sin que yo tenga que escribir la implementación manualmente.
Y escribe las queries en base a la nomenclatura de el dialecto concreto de la base de datos que esté usando (por ejemplo, MySQL, PostgreSQL, H2, etc.).

---

Entonces, en nuestra impl a BBDD, que necesitamos tener?

PAQUETE : com.curso.diccionarios.impl.bbdd
    clase Diccionario   (ENTIDADES)
    clase Palabra       (ENTIDADES)
    clase Significado   (ENTIDADES)

    interfaz DiccionarioRepository (REPOSITORIO)
    interfaz PalabraRepository (REPOSITORIO)

    clases DiccionarioDesdeBBDD                     que implementa nuestro API
    clases SuministradorDeDiccionariosDesdeBBDD     que implementa nuestro API



H2 - Memoria (base de datos en memoria para pruebas)



---

    HTTP                      JAVA 
        ServidorDeAplciaciones -> Controlador HTTP -> SuministradorDeDiccionarios

 Qué SuministradorDeDiccionariosUso para las pruebas? El de ficheros? Pues entonces ya no es unitaria!
 Prueba unitaria es AISLAR al componente: Al controlador HTTP
 - Ni quiero llamarle por HTTP a través del servidor de aplicaciones.
 - Ni quiero depender del suministrador real

    Voy a crear un MOCK del SuministradorDeDiccionarios... un Suministrador de diccionarios de cartón piedra:
        Idiomas que tienes: ES
        Palabras: "melón"
        Significados: "Fruta dulce y jugosa | Persona con pocas luces!"
        Y YA... hardcodeado!

        public class SuministradorDeDiccioanriosDeMentirijilla implements SuministradorDeDiccionarios {
            public List<String> getIdiomas() {
                return List.of("ES");
            }

            public List<String> getPalabras(String idioma) {
                return List.of("melón");
            }

            public List<String> getSignificados(String idioma, String palabra) {
                return List.of("Fruta dulce y jugosa", "Persona con pocas luces!");
            }
        }
        Lo que pasa es que no lo creo yo... que lo cree Mockito

Cuántos juegos de pruebas de integración necesito para controlador?

http->  ServidorDeAplciaciones -> Controlador HTTP -x-> Suministrador de mentirijilla


                                   Controlador HTTP --> SuministradorDeDiccionariosDeVerdadDeLaBuena

Y luego tendré la prueba de SISTEMA


http->  ServidorDeAplciaciones -> Controlador HTTP  --> SuministradorDeDiccionariosDeVerdadDeLaBuena
