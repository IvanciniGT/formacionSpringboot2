/** Lo que el usuario quiere buscar: una palabra en el diccionario de un idioma. */
export interface Busqueda {
  readonly palabra: string;
  readonly idioma: string;
}

/**
 * Todo lo que puede pasar al buscar una palabra. Es la misma lista que los métodos de
 * SalidaAlUsuario en el backend, por el mismo motivo: quien decide QUÉ ha pasado (la lógica)
 * no decide CÓMO se cuenta (los componentes).
 *
 * Como cada caso lleva su «tipo», el compilador obliga a quien lo pinte a tratarlos todos.
 */
export type Resultado =
  | {
      readonly tipo: 'significados';
      readonly palabra: string;
      readonly idioma: string;
      readonly significados: readonly string[];
    }
  | { readonly tipo: 'palabraNoEncontrada'; readonly palabra: string; readonly idioma: string }
  | { readonly tipo: 'idiomaNoSoportado'; readonly idioma: string }
  | { readonly tipo: 'usoIncorrecto' }
  | { readonly tipo: 'errorInesperado'; readonly mensaje: string };
