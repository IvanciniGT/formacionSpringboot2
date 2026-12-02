# diccionarios-impl-ficheros

Implementación de `diccionarios-api` que lee los diccionarios de ficheros de texto.

Este módulo tiene **dos contratos**: el que cumple (`diccionarios-api`) y el que
impone a quien le entregue diccionarios, descrito aquí. Un proyecto que publique un
diccionario (por ejemplo `diccionarios-datos-espanol`) tiene que cumplir dos cosas:

1. **Registrar su diccionario**, para que se localice solo en el classpath.
2. **Que su fichero cumpla el formato.**

Las dos están cubiertas por las pruebas de contrato que este módulo exporta.

## Cómo se localizan los diccionarios

Nadie le dice a este módulo qué diccionarios hay: los busca en el classpath con el
`ServiceLoader` de Java. Basta con añadir el jar de un diccionario a la aplicación
para que aparezca su idioma, y con quitarlo para que desaparezca.

Para eso, el proyecto que publica un diccionario:

1. Lleva su fichero como recurso, en `src/main/resources`.
2. Tiene una clase que implementa `FicheroDeDiccionario`, con constructor público sin
   argumentos, que dice de qué idioma es y abre el fichero:

   ```java
   public class DiccionarioDeEspanol implements FicheroDeDiccionario {

       @Override
       public String getIdioma() {
           return "ES";
       }

       @Override
       public InputStream abrir() {
           return getClass().getResourceAsStream("/el-fichero-del-diccionario.txt");
       }

   }
   ```

3. La registra escribiendo su nombre completo en el fichero
   `src/main/resources/META-INF/services/com.curso.diccionarios.impl.ficheros.FicheroDeDiccionario`.

Reglas:

- Solo puede haber **un diccionario por idioma** en el classpath. Si hay dos, la
  aplicación no arranca: elegir uno dependería del orden del classpath.
- `abrir()` entrega el fichero desde el principio cada vez que se le llama.
- Los ficheros se leen todos al arrancar. Si alguno no cumple el formato, la
  aplicación no arranca y el error dice el idioma y la línea.

## Leer un fichero entero

Además de implementar el API, este módulo ofrece su lector
(`LectorDeFicherosDeDiccionario.leer`, desde la 1.2.0), que devuelve todas las palabras
de un fichero con sus significados. Lo usa el programa que vuelca los diccionarios a una
base de datos: así lee los ficheros con las mismas reglas, sin un segundo lector.

## Formato de los ficheros de diccionario

Un diccionario es un fichero de texto plano (`.txt`), codificado en **UTF-8** y sin
marca BOM.

### Líneas de palabra

Cada palabra ocupa una línea, con este formato:

```
palabra=significado1|significado2|...
```

- La palabra y sus significados se separan con `=`. El separador es el **primer** `=`
  de la línea: un significado puede contener otros.
- Los significados se separan entre sí con `|`. Ni la palabra ni un significado
  pueden contener `|`.
- Una palabra tiene uno o más significados, y ninguno vacío.
- Ni la palabra ni los significados llevan espacios al principio o al final: nada de
  espacios alrededor del `=` ni de los `|`.
- Una palabra aparece en una sola línea del fichero.
- El orden de los significados en la línea es el orden en que se entregan.

### Líneas que se ignoran

- **Líneas vacías**, o que solo tengan espacios. Puede haberlas en cualquier punto
  del fichero.
- **Comentarios.** Toda línea que empiece por `#`, en la primera columna.

Cualquier otra línea es un error de formato.

### Ejemplo

```
# Diccionario de español

# Frutas
melón=Fruto grande, redondeado y de pulpa jugosa, generalmente con cáscara verde o amarilla.|Persona con pocas luces.
manzana=Fruto del manzano.

# Cuerpo humano
pie=Extremidad de la pierna que sirve para sostener el cuerpo y andar.|Base o parte en que se apoya algo.|Medida de longitud.
```

Ese fichero contiene tres palabras: `melón` con dos significados, `manzana` con uno
y `pie` con tres.

## Pruebas

En `src/test/java` conviven dos clases de pruebas, y no hay que confundirlas:

| | Qué prueban | ¿Se ejecutan aquí? | ¿Se exportan? |
|---|---|---|---|
| **Propias** | Esta implementación | Sí | No |
| **De contrato de un diccionario** (paquete `formato`) | El diccionario que publica un proyecto: su registro y su fichero | No: son abstractas | Sí, en `diccionarios-impl-ficheros-1.0.0-tests.jar` |

Entre las propias están las pruebas de contrato de `diccionarios-api`, heredadas y
ejecutadas contra esta implementación.

### Cómo comprueba su diccionario un proyecto de datos

Declara las pruebas de contrato (y JUnit, que un jar de pruebas no arrastra):

```xml
<dependency>
    <groupId>com.curso</groupId>
    <artifactId>diccionarios-impl-ficheros</artifactId>
    <version>1.0.0</version>
    <type>test-jar</type>
    <scope>test</scope>
</dependency>
```

Y las extiende diciendo solo de qué idioma es su diccionario:

```java
class DiccionarioDeEspanolTest extends PruebasDeContratoDeFicheroDeDiccionario {

    @Override
    protected String idiomaDelDiccionario() {
        return "ES";
    }

}
```

Las pruebas no reciben el fichero: lo buscan igual que lo buscará la aplicación. Así
un diccionario sin registrar no pasa. Cada regla tiene su prueba, y cuando una del
formato falla dice en qué líneas.
