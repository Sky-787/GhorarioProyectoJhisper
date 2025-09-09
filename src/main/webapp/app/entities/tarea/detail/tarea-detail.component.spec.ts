import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';

import { TareaDetailComponent } from './tarea-detail.component';

describe('Tarea Management Detail Component', () => {
  let comp: TareaDetailComponent;
  let fixture: ComponentFixture<TareaDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TareaDetailComponent],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./tarea-detail.component').then(m => m.TareaDetailComponent),
              resolve: { tarea: () => of({ id: 24938 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(TareaDetailComponent, '')
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TareaDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load tarea on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', TareaDetailComponent);

      // THEN
      expect(instance.tarea()).toEqual(expect.objectContaining({ id: 24938 }));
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
