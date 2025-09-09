import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IEstadoTarea } from '../estado-tarea.model';
import { EstadoTareaService } from '../service/estado-tarea.service';

@Component({
  templateUrl: './estado-tarea-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class EstadoTareaDeleteDialogComponent {
  estadoTarea?: IEstadoTarea;

  protected estadoTareaService = inject(EstadoTareaService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.estadoTareaService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
