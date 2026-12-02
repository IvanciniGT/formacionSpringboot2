package com.curso.diccionarios.carga;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.impl.bbdd.SuministradorDeDiccionariosDesdeBBDD;
import com.curso.diccionarios.impl.bbdd.repositorios.DiccionarioRepository;
import com.curso.diccionarios.impl.bbdd.repositorios.PalabraRepository;
import com.curso.diccionarios.impl.ficheros.FicheroDeDiccionario;
import com.curso.diccionarios.impl.ficheros.FicheroDeDiccionarioIncorrectoException;

/**
 * La carga de diccionarios en la base de datos.
 *
 * Lo cargado se comprueba leyéndolo con el suministrador de base de datos, por el API de
 * diccionarios: lo que importa no es qué filas hay, sino que luego se lea lo que había
 * en los ficheros.
 *
 * Sin transacción de prueba (NOT_SUPPORTED): la carga abre la suya, y lo que se prueba
 * es justo que, si falla, la deshace entera. Con una transacción de prueba por fuera,
 * la de la carga se uniría a ella y no se podría ver.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
@DataJpaTest
@Import(CargadorDeDiccionarios.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class CargadorDeDiccionariosTest {

    private static final FicheroDeDiccionario ESPANOL = new FicheroEnMemoria("ES", """
            # Diccionario de pruebas
            melón=Fruto grande.|Persona con pocas luces.
            pie=Extremidad de la pierna.
            """);
    private static final FicheroDeDiccionario INGLES = new FicheroEnMemoria("EN", """
            apple=A round fruit.
            pie=A baked dish.
            """);

    @Autowired
    private CargadorDeDiccionarios cargador;

    @Autowired
    private DiccionarioRepository diccionarios;

    @Autowired
    private PalabraRepository palabras;

    private SuministradorDeDiccionarios loQueHayEnLaBaseDeDatos() {
        return new SuministradorDeDiccionariosDesdeBBDD(diccionarios, palabras);
    }

    private Optional<List<String>> significadosEnLaBaseDeDatos(String idioma, String palabra) throws Exception {
        return loQueHayEnLaBaseDeDatos().getDiccionarioDe2(idioma).orElseThrow().getSignificados2(palabra);
    }

    @BeforeEach
    void empezarConLaBaseDeDatosVacia() {
        palabras.deleteAll();
        diccionarios.deleteAll();
    }

    @Test
    @DisplayName("Dados dos ficheros de diccionario, cuando los cargo en una base de datos vacía, entonces se leen de ella todas sus palabras con sus significados en orden")
    void cargaTodoLoQueHayEnLosFicheros() throws Exception {
        // Given: la base de datos vacía

        // When
        List<ResultadoDeLaCarga> resultados = cargador.cargar(List.of(ESPANOL, INGLES));

        // Then
        assertEquals(List.of(new ResultadoDeLaCarga("ES", 2, 0), new ResultadoDeLaCarga("EN", 2, 0)), resultados);
        // El contrato no dice en qué orden salen los idiomas: solo cuáles
        assertEquals(Set.of("ES", "EN"), Set.copyOf(loQueHayEnLaBaseDeDatos().getIdiomasDisponibles2()));
        assertEquals(Optional.of(List.of("Fruto grande.", "Persona con pocas luces.")), significadosEnLaBaseDeDatos("ES", "melón"));
        assertEquals(Optional.of(List.of("A baked dish.")), significadosEnLaBaseDeDatos("EN", "pie"));
    }

    @Test
    @DisplayName("Dados unos diccionarios ya cargados, cuando los vuelvo a cargar, entonces no añade nada: la carga es idempotente")
    void cargarDosVecesEsComoCargarUna() throws Exception {
        // Given
        cargador.cargar(List.of(ESPANOL, INGLES));

        // When
        List<ResultadoDeLaCarga> resultados = cargador.cargar(List.of(ESPANOL, INGLES));

        // Then
        assertEquals(List.of(new ResultadoDeLaCarga("ES", 0, 2), new ResultadoDeLaCarga("EN", 0, 2)), resultados);
        assertEquals(4, palabras.count());
        assertEquals(2, diccionarios.count());
    }

    @Test
    @DisplayName("Dado un diccionario cargado con «melón», cuando cargo una versión nueva que cambia «melón» y trae una palabra más, entonces añade la nueva y deja «melón» como estaba")
    void soloAnadeLasPalabrasQueFaltan() throws Exception {
        // Given
        cargador.cargar(List.of(ESPANOL));
        FicheroDeDiccionario versionNueva = new FicheroEnMemoria("ES", """
                melón=Otro significado.
                pie=Extremidad de la pierna.
                manzana=Fruto del manzano.
                """);

        // When
        List<ResultadoDeLaCarga> resultados = cargador.cargar(List.of(versionNueva));

        // Then
        assertEquals(List.of(new ResultadoDeLaCarga("ES", 1, 2)), resultados);
        assertEquals(Optional.of(List.of("Fruto del manzano.")), significadosEnLaBaseDeDatos("ES", "manzana"));
        assertEquals(Optional.of(List.of("Fruto grande.", "Persona con pocas luces.")), significadosEnLaBaseDeDatos("ES", "melón"));
    }

    @Test
    @DisplayName("Dado un fichero mal formado entre dos correctos, cuando los cargo, entonces falla diciendo dónde y no carga ninguno")
    void unFicheroMalFormadoNoDejaCargarNada() {
        // Given
        FicheroDeDiccionario malFormado = new FicheroEnMemoria("FR", "pomme sin igual\n");

        // When
        FicheroDeDiccionarioIncorrectoException fallo = assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> cargador.cargar(List.of(ESPANOL, malFormado, INGLES)));

        // Then
        assertTrue(fallo.getMessage().contains("Diccionario de FR, línea 1"), fallo.getMessage());
        assertEquals(0, diccionarios.count());
        assertEquals(0, palabras.count());
    }

    @Test
    @DisplayName("Dado un diccionario cuyo significado no cabe en la base de datos, cuando lo cargo después de otro correcto, entonces la base de datos se queda como estaba: no deja el primero cargado a medias")
    void siFallaAlEscribirNoQuedaNadaAMedias() {
        // Given: el fichero cumple el formato, pero la columna de significados no admite más de 255 caracteres
        FicheroDeDiccionario demasiadoLargo = new FicheroEnMemoria("FR", "pomme=" + "x".repeat(256) + "\n");

        // When
        assertThrows(DataIntegrityViolationException.class, () -> cargador.cargar(List.of(ESPANOL, demasiadoLargo)));

        // Then
        assertEquals(0, diccionarios.count());
        assertEquals(0, palabras.count());
    }

    @Test
    @DisplayName("Dados dos ficheros del mismo idioma, cuando los cargo, entonces lo rechaza sin cargar nada: no elige a ciegas")
    void rechazaDosFicherosDelMismoIdioma() {
        // Given
        FicheroDeDiccionario otroEspanol = new FicheroEnMemoria("ES", "manzana=Fruto del manzano.\n");

        // When
        FicheroDeDiccionarioIncorrectoException fallo = assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> cargador.cargar(List.of(ESPANOL, otroEspanol)));

        // Then
        assertTrue(fallo.getMessage().contains("ES"), fallo.getMessage());
        assertEquals(0, diccionarios.count());
    }

    @Test
    @DisplayName("Dado un fichero que no dice de qué idioma es, cuando lo cargo, entonces lo rechaza")
    void rechazaUnFicheroSinIdioma() {
        // Given
        FicheroDeDiccionario sinIdioma = new FicheroEnMemoria(" ", "melón=Fruto grande.\n");

        // When / Then
        assertThrows(FicheroDeDiccionarioIncorrectoException.class, () -> cargador.cargar(List.of(sinIdioma)));
        assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> cargador.cargar(List.of(new FicheroEnMemoria(null, "melón=Fruto grande.\n"))));
    }

}
