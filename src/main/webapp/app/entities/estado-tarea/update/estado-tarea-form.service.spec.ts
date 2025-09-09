import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../estado-tarea.test-samples';

import { EstadoTareaFormService } from './estado-tarea-form.service';

describe('EstadoTarea Form Service', () => {
  let service: EstadoTareaFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(EstadoTareaFormService);
  });

  describe('Service methods', () => {
    describe('createEstadoTareaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createEstadoTareaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nombre: expect.any(Object),
          }),
        );
      });

      it('passing IEstadoTarea should create a new form with FormGroup', () => {
        const formGroup = service.createEstadoTareaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nombre: expect.any(Object),
          }),
        );
      });
    });

    describe('getEstadoTarea', () => {
      it('should return NewEstadoTarea for default EstadoTarea initial value', () => {
        const formGroup = service.createEstadoTareaFormGroup(sampleWithNewData);

        const estadoTarea = service.getEstadoTarea(formGroup) as any;

        expect(estadoTarea).toMatchObject(sampleWithNewData);
      });

      it('should return NewEstadoTarea for empty EstadoTarea initial value', () => {
        const formGroup = service.createEstadoTareaFormGroup();

        const estadoTarea = service.getEstadoTarea(formGroup) as any;

        expect(estadoTarea).toMatchObject({});
      });

      it('should return IEstadoTarea', () => {
        const formGroup = service.createEstadoTareaFormGroup(sampleWithRequiredData);

        const estadoTarea = service.getEstadoTarea(formGroup) as any;

        expect(estadoTarea).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IEstadoTarea should not enable id FormControl', () => {
        const formGroup = service.createEstadoTareaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewEstadoTarea should disable id FormControl', () => {
        const formGroup = service.createEstadoTareaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
