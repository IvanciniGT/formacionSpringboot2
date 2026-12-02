package com.curso.diccionarios.rest.api;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
// ResponseEntity es una respuesta HTTP (según Spring)
// Y tienen 2 cosas dentro: 
// 1. El cuerpo de la respuesta (el objeto que queremos devolver)
// 2. El código de estado HTTP (200, 404, 500, etc.)
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
/**
 * COPIA PARA LAS NOTAS del contrato REST, solo con las anotaciones de Spring.
 * El de verdad está en proyectos/diccionario/rest/api y lleva además las de OpenAPI.
 *
 * El contrato del servicio REST de diccionarios: qué rutas hay, qué se les pasa y qué
 * devuelven.
 *
 * Es una interfaz, y lleva ella las anotaciones, para que el contrato esté escrito una
 * sola vez y en un sitio que no tiene implementación. El controlador que lo implemente
 * hereda las rutas, y si se desvía del contrato no compila.
 */
@RestController
// Esta clase contiene un Controlador REST
// Y por ende provee funciones que deben ser accesibles or http.
// Y entonces, Spring :
// 1. Montar un servidor de aplicaiones java para que procese peticiones http: TOMCAT
// @RestController es una anotación DERIVADA @Component
// Y por ende:
// - Si Spring LEE este fichero (que puede no leerlo.. se lo tendremos que decir)
//   creará en automático al arrancar una instancia de esta clase: `new DiccionariosRestImplV1()`
// - Y si alguien pide una instancia de este objeto, Spring se la entrega
public class DiccionariosRestImplV1 implements DiccionariosRestApi {

    private final SuministradorDeDiccionarios suministrador;

    public DiccionariosRestImplV1(SuministradorDeDiccionarios suministrador) {
        this.suministrador = suministrador;
    }

/*
    private static DiccionarioDTO transformarStringEnDTO(String idioma){
        return new DiccionarioDTO(idioma);
    }
*/
    public ResponseEntity<List<DiccionarioDTO>> listarDiccionarios(){ // CAMINO FELIZ: HAPPY PATH
        //SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosFicheros("ruta/a/los/ficheros");
//        try{
            //List<String> idiomasDisponibles = suministrador.getIdiomasDisponibles2();
            // Este tipo de transformación es lo que llamamos un MAPEO. Transformo un tipo de objeto en otro.
            // Y Hay formas mejores de hacerlo... Mejores... más compactas
            //List<DiccionarioDTO> diccionariosADevolver=new ArrayList<>();
            //for(String diccionario: idiomasDisponibles)
            //    diccionariosADevolver.add(new DiccionarioDTO(diccionario));
            
            //List<DiccionarioDTO> diccionariosADevolver = idiomasDisponibles.stream().map(DiccionariosRestImplV1::transformarStringEnDTO).toList();
            //List<DiccionarioDTO> diccionariosADevolver = idiomasDisponibles.stream().map((String idioma) -> { return new DiccionarioDTO(idioma); }).toList();
            //List<DiccionarioDTO> diccionariosADevolver = idiomasDisponibles.stream().map( idioma ->  new DiccionarioDTO(idioma) ).toList();
            // Streams -> Implementación en Java del modelo de programación MapReduce

           //return ResponseEntity.ok(diccionariosADevolver);
           return ResponseEntity.ok(this.suministrador.getIdiomasDisponibles2().stream().map( idioma -> new DiccionarioDTO(idioma) ).toList());

//        }catch(Exception e){
//            return ResponseEntity.status(500).build();
//        }
    }

    public ResponseEntity<DiccionarioDTO> obtenerDiccionario(String idioma){
        //try{
            if(suministrador.tienesDiccionarioDe(idioma)) {
                return ResponseEntity.ok(new DiccionarioDTO(idioma));
            }else{
                return ResponseEntity.status(204).build();
            }
        //}catch(Exception e){
        //    return ResponseEntity.status(500).build();
        //}
    }

    public ResponseEntity<PalabraDTO> buscarPalabra(String idioma, String palabra){

    }

}

// DRY = Don't Repeat Yourself (No te repitas)
// Patron PROXY
// Lo que voy a crear es una clase que se pone por delante de otra.. Se interpone entre el cliente de una clase y la clase real...
// Tiene la misma forma que la clase real
// Y delega en la clase real para hacer el trabajo, añadiendo funcionalidad extra si es necesario
/*
public class DiccionariosRestImplV1GestionDeErrores implements DiccionariosRestApi {

    private final DiccionariosRestImplV1 diccionariosRestImplV1;

    private ResponseEntity<Void> tramitarException(Exception e){
        return ResponseEntity.status(500).build();
    }

    public DiccionariosRestImplV1GestionDeErrores(DiccionariosRestImplV1 diccionariosRestImplV1) {
        this.diccionariosRestImplV1 = diccionariosRestImplV1;
    }

    public ResponseEntity<List<DiccionarioDTO>> listarDiccionarios(){
        try{
            return diccionariosRestImplV1.listarDiccionarios();
        }catch(Exception e){
            return tramitarException(e);
        }
    }

    public ResponseEntity<DiccionarioDTO> obtenerDiccionario(String idioma){
        try{
            return diccionariosRestImplV1.obtenerDiccionario(idioma);
        }catch(Exception e){
            return tramitarException(e);
        }
    }

    public ResponseEntity<PalabraDTO> buscarPalabra(String idioma, String palabra){
        try{
            return diccionariosRestImplV1.buscarPalabra(idioma, palabra);
        }catch(Exception e){
            return tramitarException(e);
        }
    }

}
    */

// Esto que acabamos de hacer entra dentro del concepto AOP: Aspect Oriented Programming (Programación Orientada a Aspectos)
// Nos permite separar las preocupaciones transversales, como el manejo de excepciones, del código principal de la lógica de negocio.
// Me ayuda a respetar otro principio : SoC

// Spring este proxy me lo crea solo:

@RestControllerAdvice
// Esta notación es DERIVADA de @Component
// Y por ende, si spring LEE ESTA CLASE (que no tiene por qué )... 
// CREA UNA INSTANCIA EN AUTOMATICO al arranca la app ...
// DECLARATIVO: Spring, si hay algún error en mis controladores rest, quiero que los trates de acuero a estas funciones
public class DiccionariosRestImplV1ControllerAdvice  {

    @ExceptionHandler(DatabaseException.class)
    private ResponseEntity<Void> tramitarExceptionDeBBDD(Exception e){
        return ResponseEntity.status(500).build();
    }
    @ExceptionHandler(IOException.class)
    private ResponseEntity<Void> tramitarExceptionDeIO(Exception e){
        return ResponseEntity.status(500).build();
    }
    @ExceptionHandler(OtroException.class)
    private ResponseEntity<Void> tramitarExceptionDeOtro(Exception e){
        return ResponseEntity.status(500).build();
    }
    @ExceptionHandler(Exception.class)
    private ResponseEntity<Void> tramitarExceptionGenerica(Exception e){
        return ResponseEntity.status(500).build();
    }

}

// ^^^^^^         Controlador y su gestion de errores
/////////////////////////////////////////////////////////
/// 
/// 
/// 
/// 
/// 
/////////////////////////////////////////////////////////
/// vvvvvv        Aplicacion


@Configuration
// Spring crea una instancia de esta clase por usar @Configuration (OJO... si es que Spring lee esta clase!)
// Y ejecutará sus métodos @Bean
public class SuministradorDeDiccionariosConfiguration {
    @Bean
    // Y guardará lo que devuelvan.. en nuestro caso un `new SuministradorDeDiccionariosDesdeFicheros()`
    // Para que cuando alguienm pida un `SuministradorDeDiccionarios`, Spring le entregue esta instancia.
    public SuministradorDeDiccionarios suministradorDeDiccionarios() {
        return new SuministradorDeDiccionariosDesdeFicheros();
    }
}



//@ComponentScan(basePackages = "com.curso.diccionarios")
//Tendrá Entidades de BBDD
//@EntityScan(basePackages = "com.curso.diccionarios")
@SpringBootApplication
// Esta anotación solo es un compendio de otras anotacionens, entre ellas: @ComponentScan
public class MiAppServidor {
    public static void main(String[] args) {
        SpringApplication.run(MiAppServidor.class, args); // INVERSION DE CONTROL!
        // Spring, arranca tu la app...
    }
}