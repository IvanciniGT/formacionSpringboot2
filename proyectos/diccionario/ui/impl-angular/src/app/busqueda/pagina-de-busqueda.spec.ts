import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { routes } from '../app.routes';

const LISTADO = '/api/v1/diccionarios';
const RUTA_DE_MELON = '/api/v1/diccionarios/ES/palabras/mel%C3%B3n';

/**
 * La página entera, con el router de verdad y las rutas de la aplicación. Solo se simula el
 * servicio REST, y se le contesta a mano a cada petición.
 */
describe('PaginaDeBusqueda', () => {
  let servicio: HttpTestingController;
  let pagina: RouterTestingHarness;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes, withComponentInputBinding()),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });
    servicio = TestBed.inject(HttpTestingController);
  });

  afterEach(() => servicio.verify());

  async function abrir(url: string): Promise<void> {
    pagina = await RouterTestingHarness.create();
    await pagina.navigateByUrl(url);
  }

  async function contestar(ruta: string, cuerpo: unknown, opciones?: { status: number; statusText: string }) {
    servicio.expectOne(ruta).flush(cuerpo as object, opciones);
    await pagina.fixture.whenStable();
  }

  function html(): HTMLElement {
    return pagina.routeNativeElement as HTMLElement;
  }

  function texto(): string {
    return (html().textContent ?? '').replace(/\s+/g, ' ');
  }

  async function escribir(palabra: string): Promise<void> {
    const campo = html().querySelector<HTMLInputElement>('#palabra')!;
    campo.value = palabra;
    campo.dispatchEvent(new Event('input'));
    await pagina.fixture.whenStable();
  }

  async function pulsarBuscar(): Promise<void> {
    html().querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    await pagina.fixture.whenStable();
  }

  it('Dado que el servicio tiene dos diccionarios, cuando abro la página, entonces puedo elegirlos por su nombre y el primero ya está elegido', async () => {
    // Given
    await abrir('/');

    // When
    await contestar(LISTADO, [{ idioma: 'ES' }, { idioma: 'EN' }]);

    // Then
    const selector = html().querySelector<HTMLSelectElement>('#idioma')!;
    const opciones = [...selector.options].map((opcion) => [opcion.value, opcion.textContent?.trim()]);
    expect(opciones).toEqual([
      ['ES', 'español (ES)'],
      ['EN', 'inglés (EN)'],
    ]);
    expect(selector.value).toBe('ES');
  });

  it('Dada la página abierta, cuando escribo una palabra y pulso Buscar, entonces la búsqueda pasa a la URL, se pregunta al servicio y se enseña el resultado', async () => {
    // Given
    await abrir('/');
    await contestar(LISTADO, [{ idioma: 'ES' }, { idioma: 'EN' }]);

    // When: con espacios a los lados, que son un descuido al escribir
    await escribir('  melón ');
    await pulsarBuscar();
    await contestar(RUTA_DE_MELON, { palabra: 'melón', idioma: 'ES', significados: ['Fruto grande.'] });

    // Then
    expect(TestBed.inject(Router).url).toBe('/?idioma=ES&palabra=mel%C3%B3n');
    expect(texto()).toContain('La palabra «melón» existe en el diccionario de español (ES).');
    expect(texto()).toContain('Fruto grande.');
  });

  it('Dado un enlace a una búsqueda, cuando lo abro, entonces el formulario la enseña y aparece su resultado', async () => {
    // Given
    await abrir('/?idioma=EN&palabra=mel%C3%B3n');

    // When
    await contestar(LISTADO, [{ idioma: 'ES' }, { idioma: 'EN' }]);
    await contestar(
      '/api/v1/diccionarios/EN/palabras/mel%C3%B3n',
      { codigo: 'PALABRA_NO_ENCONTRADA', mensaje: 'No está.' },
      { status: 404, statusText: 'Not Found' },
    );

    // Then
    expect(html().querySelector<HTMLInputElement>('#palabra')!.value).toBe('melón');
    expect(html().querySelector<HTMLSelectElement>('#idioma')!.value).toBe('EN');
    expect(texto()).toContain('La palabra «melón» no existe en el diccionario de inglés (EN).');
  });

  it('Dado un enlace a un idioma sin diccionario, cuando lo abro, entonces dice que no hay diccionario de ese idioma', async () => {
    // Given
    await abrir('/?idioma=ELF&palabra=mel%C3%B3n');

    // When
    await contestar(LISTADO, [{ idioma: 'ES' }]);
    await contestar(
      '/api/v1/diccionarios/ELF/palabras/mel%C3%B3n',
      { codigo: 'IDIOMA_NO_SOPORTADO', mensaje: 'No hay diccionario del idioma ELF.' },
      { status: 404, statusText: 'Not Found' },
    );

    // Then
    expect(texto()).toContain('No tenemos diccionario de «ELF».');
  });

  it('Dado un enlace al que le falta la palabra, cuando lo abro, entonces explica cómo se busca sin preguntar al servicio', async () => {
    // When
    await abrir('/?idioma=ES');
    await contestar(LISTADO, [{ idioma: 'ES' }]);

    // Then: verify() en afterEach comprueba que no se ha buscado nada
    expect(texto()).toContain('Para buscar hay que dar una palabra y un código de idioma.');
  });

  it('Dada la palabra en blanco, cuando pulso Buscar, entonces me pide que la escriba y no busca nada', async () => {
    // Given
    await abrir('/');
    await contestar(LISTADO, [{ idioma: 'ES' }]);

    // When
    await escribir('   ');
    await pulsarBuscar();

    // Then: verify() en afterEach comprueba que no se ha buscado nada
    expect(texto()).toContain('Escribe la palabra que quieres buscar.');
    expect(TestBed.inject(Router).url).toBe('/');
  });

  it('Dado que la búsqueda falla por dentro, cuando pulso Reintentar, entonces se repite la misma búsqueda', async () => {
    // Given
    await abrir('/?idioma=ES&palabra=mel%C3%B3n');
    await contestar(LISTADO, [{ idioma: 'ES' }]);
    await contestar(
      RUTA_DE_MELON,
      { codigo: 'ERROR_INTERNO', mensaje: 'No se han podido consultar los diccionarios. Inténtalo más tarde.' },
      { status: 500, statusText: 'Internal Server Error' },
    );
    expect(texto()).toContain('Algo ha fallado y no es culpa tuya: No se han podido consultar los diccionarios.');

    // When
    const reintentar = [...html().querySelectorAll('button')].find((b) => b.textContent?.trim() === 'Reintentar')!;
    reintentar.click();
    await pagina.fixture.whenStable();
    await contestar(RUTA_DE_MELON, { palabra: 'melón', idioma: 'ES', significados: ['Fruto grande.'] });

    // Then
    expect(texto()).not.toContain('Algo ha fallado');
    expect(texto()).toContain('Fruto grande.');
  });

  it('Dado que no se pueden cargar los diccionarios, cuando pulso Reintentar, entonces se vuelven a pedir y aparecen', async () => {
    // Given
    await abrir('/');
    await contestar(LISTADO, null, { status: 502, statusText: 'Bad Gateway' });
    expect(texto()).toContain('No se han podido cargar los diccionarios.');
    expect(html().querySelector('#idioma')).toBeNull();

    // When
    html().querySelector<HTMLButtonElement>('button[type=button]')!.click();
    await pagina.fixture.whenStable();
    await contestar(LISTADO, [{ idioma: 'ES' }]);

    // Then
    expect(texto()).not.toContain('No se han podido cargar los diccionarios.');
    expect(html().querySelector<HTMLSelectElement>('#idioma')!.value).toBe('ES');
  });
});
