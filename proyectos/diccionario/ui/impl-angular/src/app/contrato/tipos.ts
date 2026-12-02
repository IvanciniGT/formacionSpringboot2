import type { components } from './api-diccionarios';

// Ninguno de estos tipos se escribe a mano: salen del documento OpenAPI que genera el backend
// (npm run contrato). Si el contrato cambia y esto no se regenera, «npm run contrato:comprobar» lo dice;
// si se regenera y el frontal ya no encaja, deja de compilar en vez de fallar en el navegador.

export type Diccionario = components['schemas']['Diccionario'];
export type Palabra = components['schemas']['Palabra'];
export type ErrorDelServicio = components['schemas']['Error'];
export type CodigoDeError = ErrorDelServicio['codigo'];
