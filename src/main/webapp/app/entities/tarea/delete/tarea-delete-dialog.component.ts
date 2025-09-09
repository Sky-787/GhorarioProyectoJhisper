import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ITarea } from '../tarea.model';
import { TareaService } from '../service/tarea.service';

@Component({
  templateUrl: './tarea-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class TareaDeleteDialogComponent {
  tarea?: ITarea;

  protected tareaService = inject(TareaService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.tareaService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
