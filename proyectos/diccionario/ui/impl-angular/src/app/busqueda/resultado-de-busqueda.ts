import { Component, input, output } from '@angular/core';

import { nombreDe } from '../logica/nombre-de-idioma';
import type { Resultado } from '../logica/resultado';

/**
 * Le cuenta al usuario el resultado de una búsqueda: lo que hace SalidaPorConsola en el backend,
 * con los mismos textos, pero en HTML.
 */
@Component({
  selector: 'dic-resultado-de-busqueda',
  templateUrl: './resultado-de-busqueda.html',
  styleUrl: './resultado-de-busqueda.css',
})
export class ResultadoDeBusqueda {
  readonly resultado = input.required<Resultado>();
  /** El usuario quiere repetir la búsqueda que ha fallado. */
  readonly reintentar = output<void>();

  protected readonly nombreDe = nombreDe;
}
