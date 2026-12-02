import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of } from 'rxjs';

import type { ErrorDelServicio } from '../contrato/tipos';
import {
  ClienteDeDiccionarios,
  PalabraNoRepresentableEnLaRutaError,
} from '../servicio/cliente-de-diccionarios';
import type { Busqueda, Resultado } from './resultado';

/**
 * Atiende cada búsqueda y la convierte en un Resultado: lo mismo que hace
 * LogicaDeBusquedaEnDiccionarios en el backend, pero preguntando al servicio REST en vez de a
 * los diccionarios.
 *
 * Su Observable nunca falla: cualquier problema acaba en un Resultado de tipo «errorInesperado».
 * Así quien lo usa no tiene que acordarse de capturar nada, y el usuario siempre se entera.
 */
@Injectable({ providedIn: 'root' })
export class BuscadorDePalabras {
  private readonly cliente = inject(ClienteDeDiccionarios);

  buscar(busqueda: Busqueda): Observable<Resultado> {
    const { palabra, idioma } = busqueda;
    if (palabra.trim() === '' || idioma.trim() === '') {
      return of({ tipo: 'usoIncorrecto' });
    }
    return this.cliente.buscarPalabra(idioma, palabra).pipe(
      map((encontrada): Resultado => {
        // El contrato promete al menos un significado: si llega sin ninguno, el fallo es del servicio,
        // y no se le puede decir al usuario ni que la palabra existe ni que no
        if (!Array.isArray(encontrada?.significados) || encontrada.significados.length === 0) {
          return errorInesperado(
            `el diccionario de ${idioma} tiene la palabra «${palabra}» sin ningún significado`,
          );
        }
        return {
          tipo: 'significados',
          palabra: encontrada.palabra,
          idioma: encontrada.idioma,
          significados: [...encontrada.significados],
        };
      }),
      catchError((error: unknown) => of(interpretar(error, busqueda))),
    );
  }

  /** Los códigos de idioma de los diccionarios que hay. Este sí falla, con un mensaje para el usuario. */
  idiomasDisponibles(): Observable<string[]> {
    return this.cliente.listarDiccionarios().pipe(
      map((diccionarios) => diccionarios.map((diccionario) => diccionario.idioma)),
      catchError((error: unknown) => {
        throw new Error(mensajeDeFallo(error));
      }),
    );
  }
}

function interpretar(error: unknown, { palabra, idioma }: Busqueda): Resultado {
  if (error instanceof HttpErrorResponse && error.status === 404) {
    // Un 404 puede ser dos cosas, y el contrato dice que las distingue el código, no el texto.
    // Un 404 sin ese código no es del servicio (una ruta mal escrita, un proxy): no se puede
    // decir «no existe» de una palabra por la que nadie ha preguntado de verdad
    switch (errorDelServicio(error)?.codigo) {
      case 'IDIOMA_NO_SOPORTADO':
        return { tipo: 'idiomaNoSoportado', idioma };
      case 'PALABRA_NO_ENCONTRADA':
        return { tipo: 'palabraNoEncontrada', palabra, idioma };
    }
  }
  return errorInesperado(mensajeDeFallo(error));
}

function mensajeDeFallo(error: unknown): string {
  if (error instanceof PalabraNoRepresentableEnLaRutaError) {
    return error.message;
  }
  if (error instanceof HttpErrorResponse) {
    // El servicio ya escribe sus mensajes de error para personas (y sin detalles internos)
    const delServicio = errorDelServicio(error);
    if (delServicio) {
      return delServicio.mensaje;
    }
    // 0 es que ni siquiera hubo respuesta; 502, 503 y 504 es que la dio un proxy porque el servicio no estaba
    if ([0, 502, 503, 504].includes(error.status)) {
      return 'no se ha podido contactar con el servicio de diccionarios';
    }
    return `el servicio de diccionarios ha contestado algo que no se esperaba (HTTP ${error.status})`;
  }
  return 'no se han podido consultar los diccionarios';
}

/** El cuerpo del error, si tiene la forma que promete el contrato; si no, nada. */
function errorDelServicio(error: HttpErrorResponse): ErrorDelServicio | undefined {
  const cuerpo: unknown = error.error;
  if (
    typeof cuerpo === 'object' &&
    cuerpo !== null &&
    typeof (cuerpo as ErrorDelServicio).codigo === 'string' &&
    typeof (cuerpo as ErrorDelServicio).mensaje === 'string'
  ) {
    return cuerpo as ErrorDelServicio;
  }
  return undefined;
}

function errorInesperado(mensaje: string): Resultado {
  return { tipo: 'errorInesperado', mensaje };
}
