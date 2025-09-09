import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ITarea, NewTarea } from '../tarea.model';

export type PartialUpdateTarea = Partial<ITarea> & Pick<ITarea, 'id'>;

type RestOf<T extends ITarea | NewTarea> = Omit<T, 'fechaCreacion' | 'fechaLimite'> & {
  fechaCreacion?: string | null;
  fechaLimite?: string | null;
};

export type RestTarea = RestOf<ITarea>;

export type NewRestTarea = RestOf<NewTarea>;

export type PartialUpdateRestTarea = RestOf<PartialUpdateTarea>;

export type EntityResponseType = HttpResponse<ITarea>;
export type EntityArrayResponseType = HttpResponse<ITarea[]>;

@Injectable({ providedIn: 'root' })
export class TareaService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/tareas');

  create(tarea: NewTarea): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(tarea);
    return this.http.post<RestTarea>(this.resourceUrl, copy, { observe: 'response' }).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(tarea: ITarea): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(tarea);
    return this.http
      .put<RestTarea>(`${this.resourceUrl}/${this.getTareaIdentifier(tarea)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(tarea: PartialUpdateTarea): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(tarea);
    return this.http
      .patch<RestTarea>(`${this.resourceUrl}/${this.getTareaIdentifier(tarea)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestTarea>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTarea[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getTareaIdentifier(tarea: Pick<ITarea, 'id'>): number {
    return tarea.id;
  }

  compareTarea(o1: Pick<ITarea, 'id'> | null, o2: Pick<ITarea, 'id'> | null): boolean {
    return o1 && o2 ? this.getTareaIdentifier(o1) === this.getTareaIdentifier(o2) : o1 === o2;
  }

  addTareaToCollectionIfMissing<Type extends Pick<ITarea, 'id'>>(
    tareaCollection: Type[],
    ...tareasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const tareas: Type[] = tareasToCheck.filter(isPresent);
    if (tareas.length > 0) {
      const tareaCollectionIdentifiers = tareaCollection.map(tareaItem => this.getTareaIdentifier(tareaItem));
      const tareasToAdd = tareas.filter(tareaItem => {
        const tareaIdentifier = this.getTareaIdentifier(tareaItem);
        if (tareaCollectionIdentifiers.includes(tareaIdentifier)) {
          return false;
        }
        tareaCollectionIdentifiers.push(tareaIdentifier);
        return true;
      });
      return [...tareasToAdd, ...tareaCollection];
    }
    return tareaCollection;
  }

  protected convertDateFromClient<T extends ITarea | NewTarea | PartialUpdateTarea>(tarea: T): RestOf<T> {
    return {
      ...tarea,
      fechaCreacion: tarea.fechaCreacion?.toJSON() ?? null,
      fechaLimite: tarea.fechaLimite?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restTarea: RestTarea): ITarea {
    return {
      ...restTarea,
      fechaCreacion: restTarea.fechaCreacion ? dayjs(restTarea.fechaCreacion) : undefined,
      fechaLimite: restTarea.fechaLimite ? dayjs(restTarea.fechaLimite) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestTarea>): HttpResponse<ITarea> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestTarea[]>): HttpResponse<ITarea[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
