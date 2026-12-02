package com.curso.diccionarios.impl.bbdd.entidades;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.curso.diccionarios.impl.bbdd.BaseDeDatosDePruebas;
import com.curso.diccionarios.impl.bbdd.DiccionarioDesdeBBDD;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;

/**
 * Los requisitos de los datos: cuánto cabe en cada columna, qué no se puede repetir y
 * qué se borra con qué. Escritos ANTES que las entidades, como en las notas: estas
 * pruebas son la definición del requisito.
 *
 * Ojo a CUÁNDO salta cada error. @Column(length = 255) no escribe ningún if en Java:
 * solo dice cómo crear la columna. Un significado de 256 caracteres se puede crear sin
 * problema; quien lo rechaza es la base de datos, al guardarlo. Por eso aquí se guarda
 * con saveAndFlush, que manda el INSERT en ese momento y no al final de la transacción.
 *
 * Cada prueba va en una transacción que se deshace al acabar (lo normal de @DataJpaTest).
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@DataJpaTest
class RequisitosDeLasTablasTest {

    @Autowired
    private DiccionarioRepository diccionarios;

    @Autowired
    private PalabraRepository palabras;

    // Para vaciar la caché de JPA y obligar a que lo siguiente se lea de la base de datos
    @Autowired
    private TestEntityManager jpa;

    @BeforeEach
    void empezarConLaBaseDeDatosVacia() {
        // Las pruebas de contrato no deshacen lo que guardan: podría quedar algo suyo
        BaseDeDatosDePruebas.vaciar(diccionarios, palabras);
    }

    private Diccionario dadoUnDiccionarioGuardado(String idioma) {
        Diccionario diccionario = new Diccionario();
        diccionario.setIdioma(idioma);
        return diccionarios.saveAndFlush(diccionario);
    }

    private static Palabra unaPalabra(Diccionario diccionario, String texto, String... significados) {
        Palabra palabra = new Palabra();
        palabra.setTexto(texto);
        palabra.setDiccionario(diccionario);
        for (String significado : significados) {
            palabra.anadirSignificado(significado);
        }
        return palabra;
    }

    private static String deLongitud(int caracteres) {
        return "x".repeat(caracteres);
    }

    // ---- Longitudes -------------------------------------------------------------------------

    @Test
    @DisplayName("Dado un significado de 255 caracteres, cuando lo guardo, entonces se guarda y se lee entero")
    void unSignificadoDe255CaracteresCabe() {
        // Given
        Diccionario espanol = dadoUnDiccionarioGuardado("ES");
        String significado = deLongitud(Significado.LONGITUD_DEL_TEXTO);

        // When
        palabras.saveAndFlush(unaPalabra(espanol, "melón", significado));
        jpa.clear();

        // Then
        assertEquals(List.of(significado), new DiccionarioDesdeBBDD(espanol, palabras).getSignificados("melón").orElseThrow());
    }

    @Test
    @DisplayName("Dado un significado de 256 caracteres, cuando lo guardo, entonces la base de datos lo rechaza")
    void unSignificadoDe256CaracteresNoCabe() {
        // Given
        Palabra palabra = unaPalabra(dadoUnDiccionarioGuardado("ES"), "melón", deLongitud(Significado.LONGITUD_DEL_TEXTO + 1));

        // When / Then
        assertThrows(DataIntegrityViolationException.class, () -> palabras.saveAndFlush(palabra));
    }

    @Test
    @DisplayName("Dado un texto de 256 caracteres, cuando solo creo el significado sin guardarlo, entonces no falla: @Column no comprueba nada en Java")
    void laLongitudNoSeCompruebaAlCrearElObjeto() {
        // Given
        Significado significado = new Significado();

        // When / Then
        assertDoesNotThrow(() -> significado.setTexto(deLongitud(Significado.LONGITUD_DEL_TEXTO + 1)));
    }

    @Test
    @DisplayName("Dada una palabra de 50 caracteres, cuando la guardo, entonces se guarda")
    void unaPalabraDe50CaracteresCabe() {
        // Given
        Palabra palabra = unaPalabra(dadoUnDiccionarioGuardado("ES"), deLongitud(Palabra.LONGITUD_DEL_TEXTO), "Significado.");

        // When / Then
        assertDoesNotThrow(() -> palabras.saveAndFlush(palabra));
    }

    @Test
    @DisplayName("Dada una palabra de 51 caracteres, cuando la guardo, entonces la base de datos la rechaza")
    void unaPalabraDe51CaracteresNoCabe() {
        // Given
        Palabra palabra = unaPalabra(dadoUnDiccionarioGuardado("ES"), deLongitud(Palabra.LONGITUD_DEL_TEXTO + 1), "Significado.");

        // When / Then
        assertThrows(DataIntegrityViolationException.class, () -> palabras.saveAndFlush(palabra));
    }

    @Test
    @DisplayName("Dado un código de idioma de 10 caracteres, cuando guardo su diccionario, entonces se guarda; con 11, la base de datos lo rechaza")
    void elCodigoDeIdiomaCabeHasta10Caracteres() {
        // Given / When / Then
        assertDoesNotThrow(() -> dadoUnDiccionarioGuardado(deLongitud(Diccionario.LONGITUD_DEL_IDIOMA)));
        assertThrows(DataIntegrityViolationException.class,
                () -> dadoUnDiccionarioGuardado("y".repeat(Diccionario.LONGITUD_DEL_IDIOMA + 1)));
    }

    // ---- Lo que no se puede repetir -----------------------------------------------------------

    @Test
    @DisplayName("Dado un diccionario de español ya guardado, cuando guardo otro de español, entonces la base de datos lo rechaza")
    void noPuedeHaberDosDiccionariosDelMismoIdioma() {
        // Given
        dadoUnDiccionarioGuardado("ES");

        // When / Then
        assertThrows(DataIntegrityViolationException.class, () -> dadoUnDiccionarioGuardado("ES"));
    }

    @Test
    @DisplayName("Dado un diccionario que ya tiene «melón», cuando guardo otra vez «melón» en él, entonces la base de datos la rechaza")
    void unaPalabraNoSePuedeRepetirEnElMismoDiccionario() {
        // Given
        Diccionario espanol = dadoUnDiccionarioGuardado("ES");
        palabras.saveAndFlush(unaPalabra(espanol, "melón", "Fruto grande."));

        // When / Then
        assertThrows(DataIntegrityViolationException.class,
                () -> palabras.saveAndFlush(unaPalabra(espanol, "melón", "Otra vez.")));
    }

    @Test
    @DisplayName("Dados los diccionarios de español e inglés, cuando guardo «pie» en los dos, entonces se guarda en los dos: la misma palabra puede estar en varios idiomas")
    void unaPalabraPuedeEstarEnVariosDiccionarios() {
        // Given
        Diccionario espanol = dadoUnDiccionarioGuardado("ES");
        Diccionario ingles = dadoUnDiccionarioGuardado("EN");

        // When
        palabras.saveAndFlush(unaPalabra(espanol, "pie", "Extremidad de la pierna."));
        palabras.saveAndFlush(unaPalabra(ingles, "pie", "A baked dish."));

        // Then
        assertEquals(2, palabras.count());
    }

    @Test
    @DisplayName("Dada una palabra sin diccionario, cuando la guardo, entonces la base de datos la rechaza")
    void unaPalabraTieneQueSerDeUnDiccionario() {
        // Given
        Palabra huerfana = unaPalabra(null, "melón", "Fruto grande.");

        // When / Then
        assertThrows(DataIntegrityViolationException.class, () -> palabras.saveAndFlush(huerfana));
    }

    // ---- Lo que se borra con qué -------------------------------------------------------------

    @Test
    @DisplayName("Dada una palabra con dos significados, cuando la borro, entonces sus significados se borran con ella")
    void alBorrarUnaPalabraSeBorranSusSignificados() {
        // Given
        Palabra melon = palabras.saveAndFlush(unaPalabra(dadoUnDiccionarioGuardado("ES"), "melón", "Fruto.", "Persona."));

        // When
        palabras.delete(melon);
        palabras.flush();

        // Then
        assertEquals(0L, jpa.getEntityManager().createQuery("select count(s) from Significado s", Long.class).getSingleResult());
    }

    @Test
    @DisplayName("Dada una palabra con dos significados, cuando quito uno de su lista y la guardo, entonces ese significado desaparece de la base de datos")
    void alQuitarUnSignificadoDeLaListaSeBorra() {
        // Given
        Diccionario espanol = dadoUnDiccionarioGuardado("ES");
        Palabra melon = palabras.saveAndFlush(unaPalabra(espanol, "melón", "Fruto.", "Persona."));

        // When
        melon.getSignificados().remove(1);
        palabras.saveAndFlush(melon);
        jpa.clear();

        // Then
        assertEquals(List.of("Fruto."), new DiccionarioDesdeBBDD(espanol, palabras).getSignificados("melón").orElseThrow());
    }

    // ---- Lo que escribe Lombok ----------------------------------------------------------------

    @Test
    @DisplayName("Dada una palabra con significados, cuando la convierto en texto o calculo su hashCode, entonces no entra en un bucle sin fin entre palabra y significados")
    void elCodigoDeLombokNoSeMeteEnBucle() {
        // Given: cada significado apunta a su palabra, y la palabra a sus significados
        Palabra melon = unaPalabra(dadoUnDiccionarioGuardado("ES"), "melón", "Fruto.");

        // When / Then
        String texto = assertDoesNotThrow(melon::toString);
        assertDoesNotThrow(melon::hashCode);
        assertDoesNotThrow(() -> melon.getSignificados().get(0).toString());
        assertTrue(texto.contains("melón"), texto);
    }

}
