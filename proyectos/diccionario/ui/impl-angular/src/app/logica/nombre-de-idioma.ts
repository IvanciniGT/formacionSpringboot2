const NOMBRES = new Intl.DisplayNames(['es'], { type: 'language', fallback: 'code' });

/**
 * El idioma como lo diría una persona, con su código al lado: «español (ES)».
 * Si no se conoce ese código, solo el código entre comillas: «ELF».
 *
 * Es la misma regla que SalidaPorConsola en el backend, para que la consola y la web digan lo mismo.
 */
export function nombreDe(idioma: string): string {
  let nombre: string | undefined;
  try {
    nombre = NOMBRES.of(idioma.toLowerCase());
  } catch {
    // Lanza RangeError si ni siquiera tiene forma de código de idioma («ES ES», «»...)
    nombre = undefined;
  }
  // Para un código que no conoce devuelve el propio código: eso no es un nombre
  if (!nombre || nombre.trim() === '' || nombre.toLowerCase() === idioma.toLowerCase()) {
    return `«${idioma}»`;
  }
  return `${nombre} (${idioma})`;
}
