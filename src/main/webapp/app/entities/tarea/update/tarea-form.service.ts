import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITarea, NewTarea } from '../tarea.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITarea for edit and NewTareaFormGroupInput for create.
 */
type TareaFormGroupInput = ITarea | PartialWithRequiredKeyOf<NewTarea>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITarea | NewTarea> = Omit<T, 'fechaCreacion' | 'fechaLimite'> & {
  fechaCreacion?: string | null;
  fechaLimite?: string | null;
};

type TareaFormRawValue = FormValueOf<ITarea>;

type NewTareaFormRawValue = FormValueOf<NewTarea>;

type TareaFormDefaults = Pick<NewTarea, 'id' | 'fechaCreacion' | 'fechaLimite'>;

type TareaFormGroupContent = {
  id: FormControl<TareaFormRawValue['id'] | NewTarea['id']>;
  titulo: FormControl<TareaFormRawValue['titulo']>;
  descripcion: FormControl<TareaFormRawValue['descripcion']>;
  fechaCreacion: FormControl<TareaFormRawValue['fechaCreacion']>;
  fechaLimite: FormControl<TareaFormRawValue['fechaLimite']>;
};

export type TareaFormGroup = FormGroup<TareaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TareaFormService {
  createTareaFormGroup(tarea: TareaFormGroupInput = { id: null }): TareaFormGroup {
    const tareaRawValue = this.convertTareaToTareaRawValue({
      ...this.getFormDefaults(),
      ...tarea,
    });
    return new FormGroup<TareaFormGroupContent>({
      id: new FormControl(
        { value: tareaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      titulo: new FormControl(tareaRawValue.titulo, {
        validators: [Validators.required],
      }),
      descripcion: new FormControl(tareaRawValue.descripcion, {
        validators: [Validators.maxLength(2000)],
      }),
      fechaCreacion: new FormControl(tareaRawValue.fechaCreacion),
      fechaLimite: new FormControl(tareaRawValue.fechaLimite),
    });
  }

  getTarea(form: TareaFormGroup): ITarea | NewTarea {
    return this.convertTareaRawValueToTarea(form.getRawValue() as TareaFormRawValue | NewTareaFormRawValue);
  }

  resetForm(form: TareaFormGroup, tarea: TareaFormGroupInput): void {
    const tareaRawValue = this.convertTareaToTareaRawValue({ ...this.getFormDefaults(), ...tarea });
    form.reset(
      {
        ...tareaRawValue,
        id: { value: tareaRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): TareaFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      fechaCreacion: currentTime,
      fechaLimite: currentTime,
    };
  }

  private convertTareaRawValueToTarea(rawTarea: TareaFormRawValue | NewTareaFormRawValue): ITarea | NewTarea {
    return {
      ...rawTarea,
      fechaCreacion: dayjs(rawTarea.fechaCreacion, DATE_TIME_FORMAT),
      fechaLimite: dayjs(rawTarea.fechaLimite, DATE_TIME_FORMAT),
    };
  }

  private convertTareaToTareaRawValue(
    tarea: ITarea | (Partial<NewTarea> & TareaFormDefaults),
  ): TareaFormRawValue | PartialWithRequiredKeyOf<NewTareaFormRawValue> {
    return {
      ...tarea,
      fechaCreacion: tarea.fechaCreacion ? tarea.fechaCreacion.format(DATE_TIME_FORMAT) : undefined,
      fechaLimite: tarea.fechaLimite ? tarea.fechaLimite.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
