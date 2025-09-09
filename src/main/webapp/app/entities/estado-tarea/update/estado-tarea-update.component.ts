import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IEstadoTarea } from '../estado-tarea.model';
import { EstadoTareaService } from '../service/estado-tarea.service';
import { EstadoTareaFormGroup, EstadoTareaFormService } from './estado-tarea-form.service';

@Component({
  selector: 'jhi-estado-tarea-update',
  templateUrl: './estado-tarea-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class EstadoTareaUpdateComponent implements OnInit {
  isSaving = false;
  estadoTarea: IEstadoTarea | null = null;

  protected estadoTareaService = inject(EstadoTareaService);
  protected estadoTareaFormService = inject(EstadoTareaFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EstadoTareaFormGroup = this.estadoTareaFormService.createEstadoTareaFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ estadoTarea }) => {
      this.estadoTarea = estadoTarea;
      if (estadoTarea) {
        this.updateForm(estadoTarea);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const estadoTarea = this.estadoTareaFormService.getEstadoTarea(this.editForm);
    if (estadoTarea.id !== null) {
      this.subscribeToSaveResponse(this.estadoTareaService.update(estadoTarea));
    } else {
      this.subscribeToSaveResponse(this.estadoTareaService.create(estadoTarea));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IEstadoTarea>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(estadoTarea: IEstadoTarea): void {
    this.estadoTarea = estadoTarea;
    this.estadoTareaFormService.resetForm(this.editForm, estadoTarea);
  }
}
