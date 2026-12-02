import { ComponentFixture, TestBed } from '@angular/core/testing';

import type { Resultado } from '../logica/resultado';
import { ResultadoDeBusqueda } from './resultado-de-busqueda';

describe('ResultadoDeBusqueda', () => {
  let fixture: ComponentFixture<ResultadoDeBusqueda>;

  async function pintar(resultado: Resultado): Promise<HTMLElement> {
    fixture = TestBed.createComponent(ResultadoDeBusqueda);
    fixture.componentRef.setInput('resultado', resultado);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  /** El texto como lo leería una persona: sin los saltos y sangrados del HTML. */
  function texto(elemento: Element): string {
    return (elemento.textContent ?? '').replace(/\s+/g, ' ').trim();
  }

  it('Dada una palabra con varios significados, cuando la pinto, entonces dice que existe y los numera en orden', async () => {
    // When
    const html = await pintar({
      tipo: 'significados',
      palabra: 'melón',
      idioma: 'ES',
      significados: ['Fruto grande.', 'Persona torpe.'],
    });

    // Then
    expect(texto(html)).toContain('La palabra «melón» existe en el diccionario de español (ES).');
    expect(texto(html)).toContain('Sus significados son:');
    const significados = [...html.querySelectorAll('ol > li')].map(texto);
    expect(significados).toEqual(['Fruto grande.', 'Persona torpe.']);
  });

  it('Dada una palabra con un solo significado, cuando la pinto, entonces habla en singular', async () => {
    // When
    const html = await pintar({ tipo: 'significados', palabra: 'melón', idioma: 'ES', significados: ['Fruto.'] });

    // Then
    expect(texto(html)).toContain('Su significado es:');
    expect(texto(html)).not.toContain('Sus significados son:');
  });

  it('Dada una palabra que no está, cuando la pinto, entonces lo dice y pide revisar los acentos', async () => {
    // When
    const html = await pintar({ tipo: 'palabraNoEncontrada', palabra: 'melón', idioma: 'EN' });

    // Then
    expect(texto(html)).toContain('La palabra «melón» no existe en el diccionario de inglés (EN).');
    expect(texto(html)).toContain('Revisa que esté bien escrita, con sus acentos.');
    expect(html.querySelector('ol')).toBeNull();
  });

  it('Dado un idioma sin diccionario, cuando lo pinto, entonces lo dice como un problema', async () => {
    // When
    const html = await pintar({ tipo: 'idiomaNoSoportado', idioma: 'ELF' });

    // Then
    expect(texto(html)).toBe('No tenemos diccionario de «ELF».');
    expect(html.querySelector('[role=alert]')).not.toBeNull();
  });

  it('Dado un uso incorrecto, cuando lo pinto, entonces explica cómo se busca con un ejemplo que funciona', async () => {
    // When
    const html = await pintar({ tipo: 'usoIncorrecto' });

    // Then
    expect(texto(html)).toContain('Para buscar hay que dar una palabra y un código de idioma.');
    expect(html.querySelector('a')?.getAttribute('href')).toBe('?idioma=ES&palabra=mel%C3%B3n');
  });

  it('Dado un error inesperado, cuando lo pinto, entonces dice que no es culpa del usuario y deja reintentar', async () => {
    // Given
    const html = await pintar({ tipo: 'errorInesperado', mensaje: 'no se ha podido contactar con el servicio' });
    let reintentos = 0;
    fixture.componentInstance.reintentar.subscribe(() => reintentos++);

    // When
    html.querySelector('button')!.click();

    // Then
    expect(texto(html)).toContain('Algo ha fallado y no es culpa tuya: no se ha podido contactar con el servicio.');
    expect(reintentos).toBe(1);
  });
});
