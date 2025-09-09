import { IEstadoTarea, NewEstadoTarea } from './estado-tarea.model';

export const sampleWithRequiredData: IEstadoTarea = {
  id: 23381,
  nombre: 'squeaky',
};

export const sampleWithPartialData: IEstadoTarea = {
  id: 22376,
  nombre: 'mean weighty censor',
};

export const sampleWithFullData: IEstadoTarea = {
  id: 997,
  nombre: 'oh',
};

export const sampleWithNewData: NewEstadoTarea = {
  nombre: 'as muted precedent',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
