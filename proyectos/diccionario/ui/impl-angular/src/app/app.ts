import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'dic-root',
  imports: [RouterOutlet],
  template: '<router-outlet />',
})
export class App {}
