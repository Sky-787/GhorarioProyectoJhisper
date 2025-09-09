import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IEstadoTarea, NewEstadoTarea } from '../estado-tarea.model';

export type PartialUpdateEstadoTarea = Partial<IEstadoTarea> & Pick<IEstadoTarea, 'id'>;

export type EntityResponseType = HttpResponse<IEstadoTarea>;
export type EntityArrayResponseType = HttpResponse<IEstadoTarea[]>;

@Injectable({ providedIn: 'root' })
export class EstadoTareaService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/estado-tareas');

  create(estadoTarea: NewEstadoTarea): Observable<EntityResponseType> {
    return this.http.post<IEstadoTarea>(this.resourceUrl, estadoTarea, { observe: 'response' });
  }

  update(estadoTarea: IEstadoTarea): Observable<EntityResponseType> {
    return this.http.put<IEstadoTarea>(`${this.resourceUrl}/${this.getEstadoTareaIdentifier(estadoTarea)}`, estadoTarea, {
      observe: 'response',
    });
  }

  partialUpdate(estadoTarea: PartialUpdateEstadoTarea): Observable<EntityResponseType> {
    return this.http.patch<IEstadoTarea>(`${this.resourceUrl}/${this.getEstadoTareaIdentifier(estadoTarea)}`, estadoTarea, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IEstadoTarea>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IEstadoTarea[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getEstadoTareaIdentifier(estadoTarea: Pick<IEstadoTarea, 'id'>): number {
    return estadoTarea.id;
  }

  compareEstadoTarea(o1: Pick<IEstadoTarea, 'id'> | null, o2: Pick<IEstadoTarea, 'id'> | null): boolean {
    return o1 && o2 ? this.getEstadoTareaIdentifier(o1) === this.getEstadoTareaIdentifier(o2) : o1 === o2;
  }

  addEstadoTareaToCollectionIfMissing<Type extends Pick<IEstadoTarea, 'id'>>(
    estadoTareaCollection: Type[],
    ...estadoTareasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const estadoTareas: Type[] = estadoTareasToCheck.filter(isPresent);
    if (estadoTareas.length > 0) {
      const estadoTareaCollectionIdentifiers = estadoTareaCollection.map(estadoTareaItem => this.getEstadoTareaIdentifier(estadoTareaItem));
      const estadoTareasToAdd = estadoTareas.filter(estadoTareaItem => {
        const estadoTareaIdentifier = this.getEstadoTareaIdentifier(estadoTareaItem);
        if (estadoTareaCollectionIdentifiers.includes(estadoTareaIdentifier)) {
          return false;
        }
        estadoTareaCollectionIdentifiers.push(estadoTareaIdentifier);
        return true;
      });
      return [...estadoTareasToAdd, ...estadoTareaCollection];
    }
    return estadoTareaCollection;
  }
}
