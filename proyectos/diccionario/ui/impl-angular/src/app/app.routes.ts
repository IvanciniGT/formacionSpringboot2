import { Routes } from '@angular/router';

import { PaginaDeBusqueda } from './busqueda/pagina-de-busqueda';

export const routes: Routes = [
  { path: '', component: PaginaDeBusqueda },
  { path: '**', redirectTo: '' },
];
