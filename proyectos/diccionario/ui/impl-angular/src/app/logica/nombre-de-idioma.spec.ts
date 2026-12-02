import { nombreDe } from './nombre-de-idioma';

describe('nombreDe', () => {
  it.each([
    ['ES', 'español (ES)'],
    ['EN', 'inglés (EN)'],
    ['FR', 'francés (FR)'],
    ['es', 'español (es)'],
  ])('Dado el código %s, cuando pido su nombre, entonces es «%s»', (codigo, esperado) => {
    expect(nombreDe(codigo)).toBe(esperado);
  });

  it.each(['ELF', 'ES ES', ''])(
    'Dado un código que no es de ningún idioma («%s»), cuando pido su nombre, entonces es el código entre comillas',
    (codigo) => {
      expect(nombreDe(codigo)).toBe(`«${codigo}»`);
    },
  );
});
