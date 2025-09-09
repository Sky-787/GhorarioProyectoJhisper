import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ITarea } from '../tarea.model';

@Component({
  selector: 'jhi-tarea-detail',
  templateUrl: './tarea-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatetimePipe],
})
export class TareaDetailComponent {
  tarea = input<ITarea | null>(null);

  previousState(): void {
    window.history.back();
  }
}
