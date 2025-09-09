import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IEstadoTarea } from '../estado-tarea.model';
import { EstadoTareaService } from '../service/estado-tarea.service';

const estadoTareaResolve = (route: ActivatedRouteSnapshot): Observable<null | IEstadoTarea> => {
  const id = route.params.id;
  if (id) {
    return inject(EstadoTareaService)
      .find(id)
      .pipe(
        mergeMap((estadoTarea: HttpResponse<IEstadoTarea>) => {
          if (estadoTarea.body) {
            return of(estadoTarea.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default estadoTareaResolve;
