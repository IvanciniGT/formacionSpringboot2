import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { BuscadorDePalabras } from './buscador-de-palabras';
import type { Busqueda, Resultado } from './resultado';

const RUTA_DE_MELON = '/api/v1/diccionarios/ES/palabras/mel%C3%B3n';
const MELON: Busqueda = { palabra: 'melón', idioma: 'ES' };

describe('BuscadorDePalabras', () => {
  let buscador: BuscadorDePalabras;
  let servicio: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    buscador = TestBed.inject(BuscadorDePalabras);
    servicio = TestBed.inject(HttpTestingController);
  });

  afterEach(() => servicio.verify());

  /** Lanza la búsqueda, deja que el servicio conteste lo que se le diga y devuelve el resultado. */
  function buscarYContestar(
    busqueda: Busqueda,
    ruta: string,
    cuerpo: unknown,
    opciones?: { status: number; statusText: string },
  ): Resultado | undefined {
    let resultado: Resultado | undefined;
    let fallo: unknown;
    buscador.buscar(busqueda).subscribe({ next: (r) => (resultado = r), error: (e) => (fallo = e) });
    servicio.expectOne(ruta).flush(cuerpo as object, opciones);
    // El Observable del buscador promete no fallar nunca
    expect(fallo).toBeUndefined();
    return resultado;
  }

  describe('buscar', () => {
    it('Dado que el servicio encuentra la palabra, cuando la busco, entonces el resultado lleva sus significados en orden', () => {
      // When
      const resultado = buscarYContestar(MELON, RUTA_DE_MELON, {
        palabra: 'melón',
        idioma: 'ES',
        significados: ['Fruto grande.', 'Persona torpe.'],
      });

      // Then
      expect(resultado).toEqual({
        tipo: 'significados',
        palabra: 'melón',
        idioma: 'ES',
        significados: ['Fruto grande.', 'Persona torpe.'],
      });
    });

    it('Dado que el servicio contesta 404 PALABRA_NO_ENCONTRADA, cuando busco, entonces la palabra no está en ese diccionario', () => {
      // When
      const resultado = buscarYContestar(
        { palabra: 'archilococo', idioma: 'ES' },
        '/api/v1/diccionarios/ES/palabras/archilococo',
        { codigo: 'PALABRA_NO_ENCONTRADA', mensaje: 'La palabra archilococo no está en el diccionario de ES.' },
        { status: 404, statusText: 'Not Found' },
      );

      // Then
      expect(resultado).toEqual({ tipo: 'palabraNoEncontrada', palabra: 'archilococo', idioma: 'ES' });
    });

    it('Dado que el servicio contesta 404 IDIOMA_NO_SOPORTADO, cuando busco, entonces no hay diccionario de ese idioma', () => {
      // When
      const resultado = buscarYContestar(
        { palabra: 'melón', idioma: 'ELF' },
        '/api/v1/diccionarios/ELF/palabras/mel%C3%B3n',
        { codigo: 'IDIOMA_NO_SOPORTADO', mensaje: 'No hay diccionario del idioma ELF.' },
        { status: 404, statusText: 'Not Found' },
      );

      // Then
      expect(resultado).toEqual({ tipo: 'idiomaNoSoportado', idioma: 'ELF' });
    });

    it('Dado un 404 que no trae el error del contrato, cuando busco, entonces es un error inesperado y no «la palabra no existe»', () => {
      // Given: lo que contesta Spring, o un proxy, cuando la ruta no existe
      const cuerpo = '<html><body>Not Found</body></html>';

      // When
      const resultado = buscarYContestar(MELON, RUTA_DE_MELON, cuerpo, { status: 404, statusText: 'Not Found' });

      // Then
      expect(resultado).toEqual({
        tipo: 'errorInesperado',
        mensaje: 'el servicio de diccionarios ha contestado algo que no se esperaba (HTTP 404)',
      });
    });

    it('Dado un 404 con un código del contrato que no es de 404, cuando busco, entonces es un error inesperado', () => {
      // When
      const resultado = buscarYContestar(
        MELON,
        RUTA_DE_MELON,
        { codigo: 'ERROR_INTERNO', mensaje: 'Raro.' },
        { status: 404, statusText: 'Not Found' },
      );

      // Then
      expect(resultado?.tipo).toBe('errorInesperado');
    });

    it('Dado un 500 que trae el código de palabra no encontrada, cuando busco, entonces es un error inesperado y no «la palabra no existe»', () => {
      // Given: el servicio se contradice; no se le puede creer que la palabra no exista
      const cuerpo = { codigo: 'PALABRA_NO_ENCONTRADA', mensaje: 'La palabra melón no está en el diccionario de ES.' };

      // When
      const resultado = buscarYContestar(MELON, RUTA_DE_MELON, cuerpo, {
        status: 500,
        statusText: 'Internal Server Error',
      });

      // Then
      expect(resultado?.tipo).toBe('errorInesperado');
    });

    it('Dado que el servicio contesta 500 ERROR_INTERNO, cuando busco, entonces es un error inesperado con el mensaje del servicio', () => {
      // When
      const resultado = buscarYContestar(
        MELON,
        RUTA_DE_MELON,
        { codigo: 'ERROR_INTERNO', mensaje: 'No se han podido consultar los diccionarios. Inténtalo más tarde.' },
        { status: 500, statusText: 'Internal Server Error' },
      );

      // Then
      expect(resultado).toEqual({
        tipo: 'errorInesperado',
        mensaje: 'No se han podido consultar los diccionarios. Inténtalo más tarde.',
      });
    });

    it('Dado que el servicio no está, cuando busco, entonces es un error inesperado que dice que no se ha podido contactar', () => {
      // Given
      let resultado: Resultado | undefined;
      buscador.buscar(MELON).subscribe((r) => (resultado = r));

      // When: un fallo de red, que es lo que llega con el servidor parado
      servicio.expectOne(RUTA_DE_MELON).error(new ProgressEvent('error'), { status: 0 });

      // Then
      expect(resultado).toEqual({
        tipo: 'errorInesperado',
        mensaje: 'no se ha podido contactar con el servicio de diccionarios',
      });
    });

    it.each([502, 503, 504])(
      'Dado que un proxy contesta %d porque el servicio no está, cuando busco, entonces dice que no se ha podido contactar',
      (status) => {
        // When
        const resultado = buscarYContestar(MELON, RUTA_DE_MELON, '', { status, statusText: 'Proxy' });

        // Then
        expect(resultado).toEqual({
          tipo: 'errorInesperado',
          mensaje: 'no se ha podido contactar con el servicio de diccionarios',
        });
      },
    );

    it('Dado que el servicio entrega la palabra sin significados, cuando la busco, entonces es un error inesperado y no se dice que exista', () => {
      // When
      const resultado = buscarYContestar(MELON, RUTA_DE_MELON, { palabra: 'melón', idioma: 'ES', significados: [] });

      // Then
      expect(resultado).toEqual({
        tipo: 'errorInesperado',
        mensaje: 'el diccionario de ES tiene la palabra «melón» sin ningún significado',
      });
    });

    it.each([
      { palabra: '', idioma: 'ES' },
      { palabra: '   ', idioma: 'ES' },
      { palabra: 'melón', idioma: '' },
    ])('Dada la búsqueda %o, cuando la pido, entonces es un uso incorrecto y no se pregunta al servicio', (busqueda) => {
      // When
      let resultado: Resultado | undefined;
      buscador.buscar(busqueda).subscribe((r) => (resultado = r));

      // Then: verify() en afterEach comprueba que no ha salido ninguna petición
      expect(resultado).toEqual({ tipo: 'usoIncorrecto' });
    });

    it('Dada la palabra «..», cuando la busco, entonces es un error inesperado que lo explica, sin preguntar al servicio', () => {
      // When
      let resultado: Resultado | undefined;
      buscador.buscar({ palabra: '..', idioma: 'ES' }).subscribe((r) => (resultado = r));

      // Then
      expect(resultado).toEqual({
        tipo: 'errorInesperado',
        mensaje: '«..» no se puede consultar: no puede ir en la ruta de una URL',
      });
    });
  });

  describe('idiomasDisponibles', () => {
    it('Dado que el servicio tiene diccionarios, cuando pido los idiomas, entonces entrega sus códigos en el orden del servicio', () => {
      // Given
      let idiomas: string[] | undefined;

      // When
      buscador.idiomasDisponibles().subscribe((i) => (idiomas = i));
      servicio.expectOne('/api/v1/diccionarios').flush([{ idioma: 'ES' }, { idioma: 'EN' }]);

      // Then
      expect(idiomas).toEqual(['ES', 'EN']);
    });

    it('Dado que el servicio falla con su error, cuando pido los idiomas, entonces falla con el mensaje del servicio', () => {
      // Given
      let fallo: Error | undefined;

      // When
      buscador.idiomasDisponibles().subscribe({ error: (e) => (fallo = e) });
      servicio
        .expectOne('/api/v1/diccionarios')
        .flush(
          { codigo: 'ERROR_INTERNO', mensaje: 'Inténtalo más tarde.' },
          { status: 500, statusText: 'Internal Server Error' },
        );

      // Then
      expect(fallo?.message).toBe('Inténtalo más tarde.');
    });
  });
});
