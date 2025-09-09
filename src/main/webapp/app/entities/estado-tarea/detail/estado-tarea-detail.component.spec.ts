import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';

import { EstadoTareaDetailComponent } from './estado-tarea-detail.component';

describe('EstadoTarea Management Detail Component', () => {
  let comp: EstadoTareaDetailComponent;
  let fixture: ComponentFixture<EstadoTareaDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EstadoTareaDetailComponent],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./estado-tarea-detail.component').then(m => m.EstadoTareaDetailComponent),
              resolve: { estadoTarea: () => of({ id: 17922 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(EstadoTareaDetailComponent, '')
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EstadoTareaDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load estadoTarea on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', EstadoTareaDetailComponent);

      // THEN
      expect(instance.estadoTarea()).toEqual(expect.objectContaining({ id: 17922 }));
    });
  });

  describe('PreviousState', () => {
    it('should navigate to previous state', () => {
      jest.spyOn(window.history, 'back');
      comp.previousState();
      expect(window.history.back).toHaveBeenCalled();
    });
  });
});
