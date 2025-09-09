import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { IEstadoTarea } from '../estado-tarea.model';

@Component({
  selector: 'jhi-estado-tarea-detail',
  templateUrl: './estado-tarea-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class EstadoTareaDetailComponent {
  estadoTarea = input<IEstadoTarea | null>(null);

  previousState(): void {
    window.history.back();
  }
}
