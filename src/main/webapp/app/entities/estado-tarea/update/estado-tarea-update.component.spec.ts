import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { EstadoTareaService } from '../service/estado-tarea.service';
import { IEstadoTarea } from '../estado-tarea.model';
import { EstadoTareaFormService } from './estado-tarea-form.service';

import { EstadoTareaUpdateComponent } from './estado-tarea-update.component';

describe('EstadoTarea Management Update Component', () => {
  let comp: EstadoTareaUpdateComponent;
  let fixture: ComponentFixture<EstadoTareaUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let estadoTareaFormService: EstadoTareaFormService;
  let estadoTareaService: EstadoTareaService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [EstadoTareaUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(EstadoTareaUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(EstadoTareaUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    estadoTareaFormService = TestBed.inject(EstadoTareaFormService);
    estadoTareaService = TestBed.inject(EstadoTareaService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const estadoTarea: IEstadoTarea = { id: 10999 };

      activatedRoute.data = of({ estadoTarea });
      comp.ngOnInit();

      expect(comp.estadoTarea).toEqual(estadoTarea);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IEstadoTarea>>();
      const estadoTarea = { id: 17922 };
      jest.spyOn(estadoTareaFormService, 'getEstadoTarea').mockReturnValue(estadoTarea);
      jest.spyOn(estadoTareaService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ estadoTarea });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: estadoTarea }));
      saveSubject.complete();

      // THEN
      expect(estadoTareaFormService.getEstadoTarea).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(estadoTareaService.update).toHaveBeenCalledWith(expect.objectContaining(estadoTarea));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IEstadoTarea>>();
      const estadoTarea = { id: 17922 };
      jest.spyOn(estadoTareaFormService, 'getEstadoTarea').mockReturnValue({ id: null });
      jest.spyOn(estadoTareaService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ estadoTarea: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: estadoTarea }));
      saveSubject.complete();

      // THEN
      expect(estadoTareaFormService.getEstadoTarea).toHaveBeenCalled();
      expect(estadoTareaService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IEstadoTarea>>();
      const estadoTarea = { id: 17922 };
      jest.spyOn(estadoTareaService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ estadoTarea });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(estadoTareaService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
