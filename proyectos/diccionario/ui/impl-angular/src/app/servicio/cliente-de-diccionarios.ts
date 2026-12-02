import { HttpClient } from '@angular/common/http';
import { Injectable, InjectionToken, inject } from '@angular/core';
import { Observable, throwError } from 'rxjs';

import type { Diccionario, Palabra } from '../contrato/tipos';

/**
 * Dónde está el servicio. Vacío quiere decir «en el mismo servidor que sirve el frontal», que es
 * lo que declara el contrato (servers: "/"). Mientras se desarrolla, ese servidor es el de
 * «ng serve», que reenvía /api al backend (proxy.conf.json): así el backend no necesita CORS.
 */
export const URL_DEL_SERVICIO = new InjectionToken<string>('URL_DEL_SERVICIO', {
  providedIn: 'root',
  factory: () => '',
});

export const RUTA = '/api/v1/diccionarios';

/**
 * Hay palabras que no pueden viajar en una ruta: «.» y «..» el navegador las entiende como
 * «esta carpeta» y «la de arriba» y las quita de la URL antes de enviarla (escritas como %2E
 * también). «GET .../ES/palabras/..» acabaría pidiendo «.../ES», y el servidor contestaría
 * otra cosa con un 200. Mejor no enviarla.
 */
export class PalabraNoRepresentableEnLaRutaError extends Error {
  constructor(readonly valor: string) {
    super(`«${valor}» no se puede consultar: no puede ir en la ruta de una URL`);
    this.name = 'PalabraNoRepresentableEnLaRutaError';
  }
}

/**
 * El cliente HTTP del contrato: una función por operación, con los tipos del documento OpenAPI.
 *
 * No interpreta nada. Si el servicio contesta un 404 o un 500, el Observable falla con el
 * HttpErrorResponse tal cual: decidir qué significa es cosa de quien lo usa.
 */
@Injectable({ providedIn: 'root' })
export class ClienteDeDiccionarios {
  private readonly http = inject(HttpClient);
  private readonly base = inject(URL_DEL_SERVICIO) + RUTA;

  listarDiccionarios(): Observable<Diccionario[]> {
    return this.http.get<Diccionario[]>(this.base);
  }

  obtenerDiccionario(idioma: string): Observable<Diccionario> {
    return this.conRuta([idioma], (ruta) => this.http.get<Diccionario>(ruta));
  }

  buscarPalabra(idioma: string, palabra: string): Observable<Palabra> {
    return this.conRuta([idioma, 'palabras', palabra], (ruta) => this.http.get<Palabra>(ruta));
  }

  private conRuta<T>(segmentos: string[], pedir: (ruta: string) => Observable<T>): Observable<T> {
    const invalido = segmentos.find((segmento) => segmento === '.' || segmento === '..');
    if (invalido !== undefined) {
      return throwError(() => new PalabraNoRepresentableEnLaRutaError(invalido));
    }
    // Cada segmento se codifica por separado: una «/» dentro de la palabra no debe partir la ruta,
    // y la «ó» de «melón» tiene que viajar como %C3%B3
    return pedir([this.base, ...segmentos.map(encodeURIComponent)].join('/'));
  }
}
