import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IEstadoTarea, NewEstadoTarea } from '../estado-tarea.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEstadoTarea for edit and NewEstadoTareaFormGroupInput for create.
 */
type EstadoTareaFormGroupInput = IEstadoTarea | PartialWithRequiredKeyOf<NewEstadoTarea>;

type EstadoTareaFormDefaults = Pick<NewEstadoTarea, 'id'>;

type EstadoTareaFormGroupContent = {
  id: FormControl<IEstadoTarea['id'] | NewEstadoTarea['id']>;
  nombre: FormControl<IEstadoTarea['nombre']>;
};

export type EstadoTareaFormGroup = FormGroup<EstadoTareaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EstadoTareaFormService {
  createEstadoTareaFormGroup(estadoTarea: EstadoTareaFormGroupInput = { id: null }): EstadoTareaFormGroup {
    const estadoTareaRawValue = {
      ...this.getFormDefaults(),
      ...estadoTarea,
    };
    return new FormGroup<EstadoTareaFormGroupContent>({
      id: new FormControl(
        { value: estadoTareaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nombre: new FormControl(estadoTareaRawValue.nombre, {
        validators: [Validators.required],
      }),
    });
  }

  getEstadoTarea(form: EstadoTareaFormGroup): IEstadoTarea | NewEstadoTarea {
    return form.getRawValue() as IEstadoTarea | NewEstadoTarea;
  }

  resetForm(form: EstadoTareaFormGroup, estadoTarea: EstadoTareaFormGroupInput): void {
    const estadoTareaRawValue = { ...this.getFormDefaults(), ...estadoTarea };
    form.reset(
      {
        ...estadoTareaRawValue,
        id: { value: estadoTareaRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): EstadoTareaFormDefaults {
    return {
      id: null,
    };
  }
}
