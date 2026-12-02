
# Spring

Spring es un framework que ofrece INVERSION DE CONTROL.

La inversión de control (IoC) es un modelo de desarrollo en el que el control de las aplicaciones y su ciclo de vida se delega al framework, en lugar de ser gestionado por el propio código de la aplicación (en lugar de crearlo nosotros).

Además, esa inversión. de control nos facilita mucho el uso de ciertos patrones de desarrollo:
- Inyección de dependencias (Es un patrón que nos ayuda a respetar el principio de la inversión de dependencias)
  Una clase no debe crear instancias de los objetos que necesita, sino que en su lugar, debe recibir esas dependencias desde el exterior.
- AOP (Programación Orientada a Aspectos)...


> Principio de Inversión de la dependencia: Un componente de alto nivel no debe depender de implementaciones de componentes de bajo nivel, ambos deben depender de abstracciones.

Si lo respeto, mi código será mucho más mantenible que si no lo respto.. Y tendrá otros beneficios adicionales: Podré hacer pruebas bien!
Para cumplir este principio hemos usado muchos patrones:
- Factoria
- Singleton
- Service Locator
- Dependency Injection (Inyección de dependencias)

---

# Sobre Spring

## Como al escribir código, pido instancias de objetos que necesito

### Anotación @Autowired

Tendemos a NO USARLA

### En cualquier función que llame Spring como parametro

Esta es guay... Además, puedo aplicarla a la función CONSTRUCTORA.

## Como le digo a Spring que debe entregar cuando alguien pide una instancia de un objeto que necesita

### Anotación @Component

Esta es guay.. pero solo puedo usarla si puedo ir a la clase a escribirla.. SI LA CLASE ES MIA.

### Crear funciones con la anotación @Bean dentro de un fichero marcado como @Configuration

Esta es guay porque me permite definir cómo se crean los objetos que Spring debe entregar, incluso si no puedo modificar la clase del objeto.
Si puedo @Component MEJOR... menos código.

---

Una de las gracias de usar Spring es PODER MOVERNOS A UNA ARQUITECTURA DE COMPONENTES DESACOPLADOS (La antítesis de un MONOLITO).
Spriong es un framework. Mi código lo construyo ALREDEDOR DE SPRING.
No puedo de repente en un sistema que YA TENGO DESARROLLADO decir.. voy a meter aquí Spring.
Necesitaría REHACER MUCHISIMO DE MI SISTEMA.

Además, el usar una arquitectura de componentes desacoplados FACILITA AL EXTREMO EL TESTING!

---

# Algunos conceptos sobre testing

## Vocabulario

- Error     Los humanos cometemos errores (errar es de humanos).
     > Error al medir una pata
- Defecto   Al cometer un error, un humano puede introducir un defecto en el producto.
            El defecto es la cicatriz que queda dentro del producto como consecuencia de un error humano. 
    > La mesa tiene una pata más corta
- Fallo     Es la manifestación de un defecto al usar el producto.
            Una desviación del comportamiento esperado del producto.
    > Al apoyarnos en la mesa... la comida por el suelo!

## Para qué sirven las pruebas?

- Para asegurar el cumplimiento de unos requisitos (funcionales y no funcionales)
- Para tratar de cazar la mayor parte de defectos (bugs) antes de liberar mi código.
  Y hay 2 estrategias:
  - Buscar directamente los defectos 
   > Pruebas estáticas
  - Tratar de provocar fallos al usar el producto.. y en base a ellos... tratar de identificar los defectos que los han provocado.  
   > Pruebas dinámicas
- Saber qué tal va el proyecto
- ...

## Tipos de pruebas

Hay muchas formas de clasificar las pruebas, atendiendo a distintos criterios. No son clasificaciones excluyentes entre si.

### En base al procedimiento de ejecución:

- Pruebas estáticas: Las que no requieren usar el producto.
- Pruebas dinámicas: Las que requieren usar el producto.

### En base al objeto de prueba

- Pruebas funcionales      Las que verifican requisitos funcionales del producto.
- Pruebas no funcionales   Las que verifican requisitos no funcionales del producto.
  - De rendimiento
  - De carga
  - De estrés
  - De HA
  - De UX
  - De seguridad
  - ...

### En base al conocimiento del producto que pruebo

- Pruebas de caja negra      Las que se realizan sin conocer la implementación interna del producto, o sin usar esa información.
- Pruebas de caja blanca     Las que se realizan conociendo la implementación interna del producto, y usando esa información.

### En base al CONTEXTO de ejecución de la prueba

- Unitarias                Es la que se centra en una característica de un componente AISLADO del sistema.

> Al montar mi bicicleta... Me llega el sillín. Qué hago coél? Lo guardo en una caja.. hasta que tenga el resto de componentes?

    PRUEBAS UNITARIAS: 
    - Revisión general (PRUEBAS ESTATICAS)
    - Lo monto en un bastidor (4 hierros mal soldaos)... y:
      - Montar a una persona de 150kg.. a ver si aguanta
        ^^^ Prueba de CARGA! 
      - Me pongo con una lija a frotar el cuero... a a ver si se desgasta o aguanta (simulando el sentarse de una eprsona durante muchas horas)
        ^^^ Prueba de ESTRES 
      - Siento a una persona duyrante 4 horas.. a ver si le duele el culo o no
        ^^^ Prueba de USABILIDAD/UX

> Me llega el sistema de frenos. Qué hago? 

    PRUEBAS UNITARIAS (AISLADAS)
    - Revisión general (PRUEBAS ESTATICAS)
    - Lo monto en otro bastidor y:
        - Aprieto la palanca de freno                     sistemaDeFrenos.apretarPalanca();
          Y debe:
            - Cerrar las pastillas de frenos
            - Necesito asegurar que lo hacen con la fuerza suficiente (ejerciendo presión adecuada).
              - Sensor de presión entre las pinzas de freno.

> Estas pruebas me aseguran que la bici va a funcionar guay? QUE BICI???? Si no hay bici!
> Estas pruebas lo que me dan es CONTIANZA+1    Vamos bien <- GESTION DE PROYECTO

- Integración        Se centran en la COMUNICACION entre 2 componentes.

> Tengo la rueda y el sistema de frenos. Y les hago sus pruebas de integración
    - Monto en un bastidor el sistema de frenos y la rueda en medio de las pastillas de freno:
        - Le pego un viaje a la rueda (y que se ponga a girar)
        - Aprieto la palanca de freno                     sistemaDeFrenos.apretarPalanca();
          Y debe:
            - La rueda debe frenar
            Y MIRA QUE NO.. que las pinzas cierran y lo hacen con mucha fueza.. pero cierran poco.. y no llegan a tocar la llanta. 
            La rueda es muy estrecha para ese sistema de frenos.
            > Tengo un problema en la rueda? NO
            > Tengo un sistema de frenos defectuoso? NO
            > Tengo un problema en la COMUNICACION ENTRE ELLOS.
              El sistema de frenos con es capaz de COMUNICAR su energia a la rueda para que frene

> Estas pruebas me aseguran que la bici va a funcionar guay? QUE BICI???? Si no hay bici!
> Estas pruebas lo que me dan es CONTIANZA+1    Vamos bien <- GESTION DE PROYECTO

- De sistema
Tengo BICI COMPLETA! Hago las pruebas de sistema:
    - Monto a un tio en una bici... Le pongo a 50Kms por hora... en un circuito controlado y:
        - Aprieto la palanca de freno                     sistemaDeFrenos.apretarPalanca();
        - Y miro si la bici se detiene en menos de 20m

> Estas pruebas me aseguran que la bici va a funcionar guay? SI TOTAL

De las pruebas de sistema debe salir un SISTEMA SIN DEFECTOS (o con los menos posibles)

- De aceptación
Las pruebas de aceptación NO BUSCAN DEFECTOS... al menos en la bici!

Le entrego al cliente la bici...Y el tio se va a dar un pirulo.. y: sistemaDeFrenos.apretarPalanca();
Y dice... lo siento duro.... es incómodo! No me gusta el tacto. NO LA QUIERO!
La bici es cojonuda! Solo que no es para ese cliente!

# ...

---

Quien dice que un sistema está bien! Se comporta como debe... Esta listo? 
- El cliente???
    Me compro un coche... Y le pregunto al del concesionario... FUNCIONA? Y me dice.. tu sabras! Dímelo tu! ABSURDO!
    El cliente NUNCA ME PUEDE DECIR SI EL PRODUCTO ESTA BIEN O NO... LE DEBE LLEGAR UN PRODUCTO GUAY!
- Las pruebas son las que me dicen si el sistema está bien o no.

Otra cosa es que al cliente no le venga bien el producto... ESTEN MAL LS REQUISITOS!

Los REQUISITOS se ponen entre cliente y fabricante... Con prioridad al fabricante.. que es el experto en construir el sistema.

---

En el mundo del software ... usamos bastidores (4 hierros mal soldaos) , sensores.... estas cosas? SI
Cómo se llaman? TEST-DOUBLES
Y hay muchos tipos de test doubles:
- Spies
- Stubs
- Mocks <- Mockito
- Dummy
- Fakes
VER:
- https://martinfowler.com/articles/mocksArentStubs.html
- https://blog.cleancoder.com/uncle-bob/2014/05/14/TheLittleMocker.html

---

# MAVEN

MAVEN NO ES un Gestor de dependencias.. al menos no es solo eso.. Eso es un 5% de lo que hace maven

Maven es una herramienta de AUTOMATIZACION de tareas en proyectos de software (principalmente JAVA):
- compilación
- ejecución de tests
- empaquetado
- gestión de dependencias
- generación de documentación
- mandar mi código a un Sonarqube
- Generar una imagen de contenedor para docker/kubernetes
- ...

Realmente MAVEN no sabe hacer la O con un canuto! Todo lo que hace es a través de plugins, que son los que SI SABEN HACER COSAS CONCRETAS.

Maven de serie viene con unos 10 plugins, que yo no tengo ni por qué declara
- maven-compiler-plugin             Este plugin se encarga de compilar el código fuente de Java y las pruebas
- maven-surefire-plugin             Este plugin se encarga de ejecutar los tests de la aplicación (llamar a JUNIT)
- maven-jar-plugin                  Este plugin se encarga de empaquetar la aplicación en un archivo JAR, listo para su distribución
- maven-install-plugin

Cuando pido al go a aven, puedo indicarle que ejecute una tarea de un plugin concreto usando la sintaxis:

mvn plugin:tarea

$ mvn spring-boot:run
$ mvn spring-boot:image

Lo normal no es esto.
Maven define un flujo de trabajo para una app: GOALS (Fases del proyecto):

    compile -> test-compile -> test -> package -> install 

    Asociadas a esas fases hay tareas preconfiguradas que se ejecutan en automatico
    Cuando hago un mvn compile, pido que se ejecute hasta la fase de compilación.
    Cuando hago un mvn test, pido que se ejecute hasta la fase de test:
        Fase: compile
            Tareas: maven-compiler-plugin:compile
        Fase: test-compile
            Tareas: maven-compiler-plugin:testCompile
        Fase: test
            Tareas: maven-surefire-plugin:test

Podemos configurar tareas adicionales en esos GOALS mediante la sección de plugins en el archivo `pom.xml`.

El archivo pom.xml define la configuración de MAVEN para mi proyecto:
- Coordenadas del proyecto: Datos identificativos:
    - groupId: Identifica el grupo o la organización a la que pertenece el proyecto
    - artifactId: Identifica el proyecto dentro del grupo
    - version: Versión del proyecto

- Metadatos adicionales:
  - name: Nombre del proyecto
  - description: Descripción breve del proyecto
  - url: URL del proyecto
  - licenses: Información sobre las licencias del proyecto
  - developers: Información sobre los desarrolladores del proyecto
  - Forma de empaquetado del proyecto (jar, war, pom, etc.)

- Dependencias

- Plugins
  - Configuración de los plugins que se utilizarán en el proyecto, incluyendo sus versiones y cualquier configuración específica necesaria para su ejecución.
- Fases y qué tareas se ejecutan en cada una de ellas

Pero vamos a usar maven de una forma un poco especial: VAMOS ACREAR UN PROYECTO MULTIMODULO, que es como se crean en maven proyectos con arquitectura modulares (es decir, de componentes desacoplados que forman un todo).

---

Vamos a montar un proyecto que:
- Nos ayude a aprender Springboot (de manera natural)
- Nos ayude a entender la ventaja de trabajar con componentes desacoplados


Vamos a montar una app de CONSOLA, con diccionarios en ficheros. Y que se ejecute en local!                     1
Y acabará siendo una app web (Angular), que trabaje contra un backend HTTP REST, con diccionarios en BBDD.      2

Y la gracia de cómo vamos a crear el proyecto es que para pasar de 1 a 2, NO VAMOS A TENER QUE CAMBIAR NI UNA SOLA LINEA DE CODIGO!
ESTO DESDE EL PUNTO DE VISTA DE LA MANTENIBILIDAD es una locura! Esto es la forma de trabajar que me permitirá/asegurará que el proyecto sea fácilmente ampliable y mantenible a lo largo del tiempo. ASI QUEREMOS TRABAJAR.. y es lo contrario del MONOLITO.
Y ... Spring saldrá de forma natural!

Una vez hecho esto... os daré otro proyecto, donde os explicará algunos conceptos adicionales. DTOs, mappers.


---

diccionarios-api.jar                Que contendrá el API para el uso de diccionarios y suministradores de diccionarios - CONTRATO
diccionarios-impl-ficheros.jar      Que contendrá la implementación de los diccionarios usando ficheros                - IMPLEMENTACION
    CONTRATO NUEVO: Formato de los ficheros de diccionarios (TXT) <- ESPECIFICACION
    diccionario-español.jar
    diccionario-ingles.jar
diccionarios-ui-api.jar                  Que contendrá la interfaz de usuario para interactuar con la app - INTERFAZ
    diccionarios-ui-consola.jar          Que contendrá la implementación de la interfaz de usuario en consola - IMPLEMENTACION
diccionarios-logica-api.jar          Que contendrá la lógica de negocio para el uso de diccionarios - INTERFAZ
    diccionarios-logica-impl.jar      Que contendrá la implementación de la lógica de negocio - IMPLEMENTACION
diccionarios-app.jar                     Que contendrá la aplicación principal que integra todos los módulos - IMPLEMENTACION

---

# Versión 1

        Cliente
    -----------------------------------------------------------------------------------------------------------------------
        app.jar -> logica-api.jar -> logica-impl.jar > api.jar -> impl-ficheros.jar -> diccionario-español.jar
                                            v                                       -> diccionario-ingles.jar
                                        ui-api.jar -> ui-consola.jar

Esta app tiene problemas graves en su operación/mantenibilidad:
    - Cada usuario tiene que instalar en SU MAQUINA (entorno, que por cierto no controlo) el sistema -> MUCHAS INCIDENCIAS! Que habrá que gestionar 
        (DTP DE SOPORTE. Tickets JIRA)
    - Distintos usuarios pueden tener en el mismo momento del tiempo DISTINTAS VERSIONES DEL SISTEMA. ... lo que complica MUCHO la gestión de esas incidencias
    - Sacar un diccionario con palabras nuevas implica que todo el mundo debe REINSTALAR COSAS       -> MUCHAS INDICENCIAS
                                                                                                     -> Comportamientos DISPARES ENTRE USUARIOS
    - Cambiar el comportamiento de la búsqueda (que no sea case sentitive) implica que todos los usuarios deben actualizar su instalación -> MUCHAS INCIDENCIAS
                                                                                                     -> Comportamientos DISPARES ENTRE USUARIOS
    - Cambiar la UI implica que todos los usuarios deben actualizar su instalación -> MUCHAS INCIDENCIAS
                                                                                                     -> Comportamientos DISPARES ENTRE USUARIOS
    Me seguís?
    - A una empresa no le importa (y si es así... no sabe de lo que está hablando) que el coste de desarrollo sea bajo.
    - A una empresa le importa que el TCO (total cost of ownership) sea bajo, es decir, que el coste total de desarrollar, mantener y operar el sistema sea bajo.
    - Y muchas veces (la mayoría) para bajar el TCO, necesito subir el coste de desarrollo inicial. Y ES ACEPTABLE... DESEABLE!
    - Pero hay que entender ciertos conceptos...

# Versión 2

    Cliente                                                                            SERVIDOR
    -----------------------------------------------------------------------            -----------------------------------------------------------------------------------------
        app.jar -> logica-api.jar -> logica-impl.jar > api.jar -> impl-rest -> http ->  controlador-rest -> api.jar ->    impl-ficheros.jar -> diccionario-español.jar
                                            v                                           app2                                                -> diccionario-ingles.jar
                                        ui-api.jar -> ui-consola.jar

    Y sin cambiar ni una linea de código tendremos parte de nuestro sistema en un servidor.. y eso ya reduce mucho TCO.
    Y Lo único que necesitaré será crear:
    - impl-rest
    - controlador-rest
    PERO NO HAY QUE TOCAR NADA DE LO QUE EXISTE

# Versión 3

    Cliente                                                                            SERVIDOR
    -----------------------------------------------------------------------            -----------------------------------------------------------------------------------------
        app.jar -> logica-api.jar -> logica-impl.jar > api.jar -> impl-rest -> http ->  controlador-rest -> api.jar ->    impl-bbdd.jar  (JPA) -> BBDD
                                            v                                           -> Programa de carga inicial de la BBDD             -> BBDD
                                        ui-api.jar -> ui-consola.jar                   app2                                                 -> diccionario-español.jar
                                                                                                                          impl-ficheros.jar -> diccionario-ingles.jar

    Tiramos a la basura impl-ficheros.
    Nueva:
    - impl-bbdd

---

J2EE: Esto ya no existe -> JEE : Java Enterprise Edition
JEE y ya ni siquiera significa Java Enterprise Edition. Ahora se llama Jakarta EE.
JEE es una colección de estándares... entre ellos JPA (Java Persistence API).. que en spring nos viene de serie (hibernate + spring-jpa-data)

OJO, en Java 17 cambian las cosas.
Y SB 2 trabajaba con java 11.
SB 3 ya trabaja con java 17.
Y todas las importaciones de JEE cambian de nombre:
javax -> jakarta
    javax.validation -> jakarta.validation
    javax.persistence -> jakarta.persistence
    ...


Tu app será statefull -> stateless
El estado del frontal se mantiene en el cliente, mientras que el servidor se vuelve stateless.
Angular está pensado para controlar el estado de cliente... y necesita un backend stateless.
Apache Tiles es muy antiguo.. y etá pensado para aplicaciones server-side donde el servidor mantiene el estado y genera las vistas completas.


---

NOTA sobre pruebas unitarias vs sistema

> Nuestra prueba unitaria sobre sistema de frenos era:

- Dado un bastidor 
- Y dado que tengo montado en el el sistema de frenos
- Y dado que pongo un sensor de presion entre las pinzas de frenos
- Cuando aprieto la palanca de freno
- Entonces las piunzas se cierran
- Y el sensor de presión detecta el cierre de las pinzas

Esto qué tipo de prueba era?
- Unitaria.... Y lo es... para MI, que soy el fabricante de la bicicleta

Pero para el fabricante del sistema de frenos.. que montó:
- Palancas de freno, cables, pinzas, horquillas...
Es una prueba de sistema.

La misma prueba, depende de quien la haga será:
- Para el fabricante de la bicicleta, es una prueba unitaria.
- Para el fabricante del sistema de frenos, es una prueba de sistema.

---

# VERSION 2

Por donde empiezo?
Contrato: API REST
Qué definimos en un API REST?
- endpoints /diccionarios???
- parametros (url o body/JSON)
- verbo: GET, POST, PUT, DELETE, etc.
- respuesta (JSON)
- códigos de respuesta (errores) : 200, 207, 404, 501




    List<String> getIdiomasDisponibles();                   throws Exception; UPS???
        endpoint: /api/v1/idiomas;                      v1? El major del API REST
        verbo: GET
        respuesta: 
            BIEN: JSON : List<String>                       Código: 200 (HTTP OK)
            MAL:  JSON : {"error": "problemas en la BBDD"}  Código: 500 (HTTP Internal Server Error)

    boolean tienesDiccionarioDe(String idioma)              throws Exception; UPS???
        endpoint: /api/v1/idiomas/{idioma};                      v1? El major del API REST
        verbo: GET  |  HEAD (headers http, sin body.. más rápido... dentro de los headers tendremos el statuscode)
        respuesta: 
            BIEN_ENCONTRADO:  {}                                           Código: 200 (HTTP OK)
            BIEN_NO_ENCONTRADO:  {}                                        Código: 204 (HTTP No Content)
            MAL:   {"error": "problemas en la BBDD"}                       Código: 500 (HTTP Internal Server Error)

    boolean existe(String palabra) ;                             throws Exception; UPS???
    Optional<List<String>> getSignificados(String palabra);      throws Exception; UPS???
        endpoint: /api/v1/idiomas/{idioma}/{palabra};                      v1? El major del API REST
        verbo: GET  |  HEAD (headers http, sin body.. más rápido... dentro de los headers tendremos el statuscode)
        respuesta: 
            BIEN_ENCONTRADO:  {significados:[]}                            Código: 200 (HTTP OK)
            BIEN_NO_ENCONTRADO:  {}                                        Código: 204 (HTTP No Content)
            MAL:   {"error": "problemas en la BBDD"}                       Código: 500 (HTTP Internal Server Error)


En spring tenemos más de 200 librerias...
Saber cuales son las que tenemos que usar es una locura.
En springboot me dan starters. Son conjjuntos de librerias.. (hay como 50)... dependiendo de lo que yo quiera hacer:
- starter-web
- starter-data-jpa
- starter-security
- starter-test
- starter-mongo
- starter-actuator

Además queremos usar un BOM!
Un BOM (Bill of Materials) nos permite gestionar las versiones de todas las dependencias de Spring de manera centralizada, evitando conflictos y asegurando compatibilidad entre librerías.

Cuando cambia la version de una de las librerías de Spring, el BOM se encarga de actualizar las demás dependencias relacionadas para mantener la compatibilidad y evitar conflictos de versiones.


