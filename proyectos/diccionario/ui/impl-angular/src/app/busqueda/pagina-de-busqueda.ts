import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { Observable, catchError, map, of, startWith, switchMap } from 'rxjs';

import { BuscadorDePalabras } from '../logica/buscador-de-palabras';
import { nombreDe } from '../logica/nombre-de-idioma';
import type { Resultado } from '../logica/resultado';
import { ResultadoDeBusqueda } from './resultado-de-busqueda';

type EstadoDeLosIdiomas =
  | { readonly estado: 'cargando' }
  | { readonly estado: 'cargados'; readonly idiomas: readonly string[] }
  | { readonly estado: 'fallo'; readonly mensaje: string };

type EstadoDeLaBusqueda = { readonly tipo: 'sinBusqueda' } | { readonly tipo: 'buscando' } | Resultado;

/**
 * La página de búsqueda: recoge qué quiere buscar el usuario y le enseña el resultado.
 *
 * La búsqueda vive en la URL (?idioma=ES&palabra=melón) y no solo en el formulario. Buscar es
 * navegar, y lo que se busca se lee de la URL: así una búsqueda se puede enlazar, recargar o
 * deshacer con el botón de atrás, y solo hay un camino por el que llega una búsqueda.
 */
@Component({
  selector: 'dic-pagina-de-busqueda',
  imports: [ReactiveFormsModule, ResultadoDeBusqueda],
  templateUrl: './pagina-de-busqueda.html',
  styleUrl: './pagina-de-busqueda.css',
})
export class PaginaDeBusqueda {
  // Los rellena el router a partir de la URL (withComponentInputBinding)
  readonly idioma = input<string>();
  readonly palabra = input<string>();

  private readonly buscador = inject(BuscadorDePalabras);
  private readonly router = inject(Router);

  protected readonly nombreDe = nombreDe;

  protected readonly formulario = new FormGroup({
    palabra: new FormControl('', { nonNullable: true, validators: [Validators.required, sinBlancos] }),
    idioma: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });
  protected readonly intentoDeEnvio = signal(false);

  private readonly recargasDeIdiomas = signal(0);
  protected readonly idiomas = toSignal(
    toObservable(this.recargasDeIdiomas).pipe(switchMap(() => this.cargarIdiomas())),
    { initialValue: { estado: 'cargando' } as EstadoDeLosIdiomas },
  );

  // Cambia también al reintentar, para que se repita la misma búsqueda aunque la URL no cambie
  private readonly intentos = signal(0);
  private readonly busquedaPedida = computed(() => ({
    idioma: this.idioma(),
    palabra: this.palabra(),
    intento: this.intentos(),
  }));
  protected readonly busqueda = toSignal(
    // switchMap: si llega otra búsqueda antes de que conteste la anterior, la anterior se cancela
    // y su respuesta, que ya no interesa, no pisa a la nueva
    toObservable(this.busquedaPedida).pipe(
      switchMap(({ idioma, palabra }): Observable<EstadoDeLaBusqueda> => {
        if (idioma === undefined && palabra === undefined) {
          return of({ tipo: 'sinBusqueda' });
        }
        return this.buscador
          .buscar({ idioma: idioma ?? '', palabra: palabra ?? '' })
          .pipe(startWith({ tipo: 'buscando' } as const));
      }),
    ),
    { initialValue: { tipo: 'sinBusqueda' } as EstadoDeLaBusqueda },
  );

  constructor() {
    // Si se llega por un enlace, el formulario enseña lo que se está buscando
    effect(() => {
      const palabra = this.palabra();
      const idioma = this.idioma();
      if (palabra !== undefined) {
        this.formulario.controls.palabra.setValue(palabra);
      }
      if (idioma !== undefined) {
        this.formulario.controls.idioma.setValue(idioma);
      }
    });
    // Sin idioma elegido, el primero que haya: así para buscar basta con escribir la palabra
    effect(() => {
      const idiomas = this.idiomas();
      const control = this.formulario.controls.idioma;
      if (idiomas.estado === 'cargados' && idiomas.idiomas.length > 0 && control.value === '') {
        control.setValue(idiomas.idiomas[0]);
      }
    });
  }

  protected buscar(): void {
    this.intentoDeEnvio.set(true);
    if (this.formulario.invalid) {
      return;
    }
    // Los espacios de los lados son un descuido al escribir; los de dentro sí son parte de lo buscado
    const palabra = this.formulario.controls.palabra.value.trim();
    const idioma = this.formulario.controls.idioma.value;
    if (palabra === this.palabra() && idioma === this.idioma()) {
      // La URL ya es esa: navegar no cambiaría nada
      this.reintentar();
      return;
    }
    this.router.navigate([], { queryParams: { idioma, palabra } });
  }

  protected reintentar(): void {
    this.intentos.update((n) => n + 1);
  }

  protected recargarIdiomas(): void {
    this.recargasDeIdiomas.update((n) => n + 1);
  }

  private cargarIdiomas(): Observable<EstadoDeLosIdiomas> {
    return this.buscador.idiomasDisponibles().pipe(
      map((idiomas): EstadoDeLosIdiomas => ({ estado: 'cargados', idiomas })),
      catchError((error: Error) => of<EstadoDeLosIdiomas>({ estado: 'fallo', mensaje: error.message })),
      startWith<EstadoDeLosIdiomas>({ estado: 'cargando' }),
    );
  }
}

function sinBlancos(control: AbstractControl<string>): ValidationErrors | null {
  return control.value.trim() === '' ? { enBlanco: true } : null;
}
