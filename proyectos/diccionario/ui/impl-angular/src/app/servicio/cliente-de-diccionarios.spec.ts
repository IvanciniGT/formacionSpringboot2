import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import {
  ClienteDeDiccionarios,
  PalabraNoRepresentableEnLaRutaError,
  URL_DEL_SERVICIO,
} from './cliente-de-diccionarios';

describe('ClienteDeDiccionarios', () => {
  let cliente: ClienteDeDiccionarios;
  let servicio: HttpTestingController;

  function configurar(urlDelServicio?: string) {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        ...(urlDelServicio === undefined ? [] : [{ provide: URL_DEL_SERVICIO, useValue: urlDelServicio }]),
      ],
    });
    cliente = TestBed.inject(ClienteDeDiccionarios);
    servicio = TestBed.inject(HttpTestingController);
  }

  afterEach(() => servicio.verify());

  it('Dado el contrato, cuando listo los diccionarios, entonces pide GET /api/v1/diccionarios y entrega lo que contesta', () => {
    // Given
    configurar();
    let recibido: unknown;

    // When
    cliente.listarDiccionarios().subscribe((diccionarios) => (recibido = diccionarios));
    const peticion = servicio.expectOne('/api/v1/diccionarios');
    peticion.flush([{ idioma: 'ES' }, { idioma: 'EN' }]);

    // Then
    expect(peticion.request.method).toBe('GET');
    expect(recibido).toEqual([{ idioma: 'ES' }, { idioma: 'EN' }]);
  });

  it('Dado el contrato, cuando consulto un diccionario, entonces el idioma va en la ruta', () => {
    // Given
    configurar();

    // When
    cliente.obtenerDiccionario('ES').subscribe();

    // Then
    servicio.expectOne({ method: 'GET', url: '/api/v1/diccionarios/ES' }).flush({ idioma: 'ES' });
  });

  it('Dada una palabra con acento, cuando la busco, entonces viaja codificada en su sitio de la ruta', () => {
    // Given
    configurar();
    let recibida: unknown;

    // When
    cliente.buscarPalabra('ES', 'melón').subscribe((palabra) => (recibida = palabra));
    const peticion = servicio.expectOne('/api/v1/diccionarios/ES/palabras/mel%C3%B3n');
    peticion.flush({ palabra: 'melón', idioma: 'ES', significados: ['Fruto.'] });

    // Then
    expect(peticion.request.method).toBe('GET');
    expect(recibida).toEqual({ palabra: 'melón', idioma: 'ES', significados: ['Fruto.'] });
  });

  it('Dada una palabra con una barra, cuando la busco, entonces la barra no parte la ruta', () => {
    // Given
    configurar();

    // When
    cliente.buscarPalabra('ES', 'km/h').subscribe();

    // Then
    servicio.expectOne('/api/v1/diccionarios/ES/palabras/km%2Fh').flush({});
  });

  it.each(['.', '..'])(
    'Dada la palabra «%s», cuando la busco, entonces falla sin llegar a enviar nada',
    (palabra) => {
      // Given
      configurar();
      let error: unknown;

      // When
      cliente.buscarPalabra('ES', palabra).subscribe({ error: (e) => (error = e) });

      // Then: verify() en afterEach comprueba que no ha salido ninguna petición
      expect(error).toBeInstanceOf(PalabraNoRepresentableEnLaRutaError);
    },
  );

  it('Dado un servicio en otro servidor, cuando busco, entonces la ruta va detrás de su dirección', () => {
    // Given
    configurar('http://diccionarios.ejemplo:8080');

    // When
    cliente.buscarPalabra('EN', 'melon').subscribe();

    // Then
    servicio.expectOne('http://diccionarios.ejemplo:8080/api/v1/diccionarios/EN/palabras/melon').flush({});
  });

  it('Dado que el servicio contesta un 404, cuando busco, entonces el error llega tal cual, sin interpretar', () => {
    // Given
    configurar();
    let estado: number | undefined;
    let cuerpo: unknown;

    // When
    cliente.buscarPalabra('ES', 'archilococo').subscribe({
      error: (e) => {
        estado = e.status;
        cuerpo = e.error;
      },
    });
    servicio
      .expectOne('/api/v1/diccionarios/ES/palabras/archilococo')
      .flush({ codigo: 'PALABRA_NO_ENCONTRADA', mensaje: 'No está.' }, { status: 404, statusText: 'Not Found' });

    // Then
    expect(estado).toBe(404);
    expect(cuerpo).toEqual({ codigo: 'PALABRA_NO_ENCONTRADA', mensaje: 'No está.' });
  });
});
