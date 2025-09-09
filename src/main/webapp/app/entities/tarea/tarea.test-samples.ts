import dayjs from 'dayjs/esm';

import { ITarea, NewTarea } from './tarea.model';

export const sampleWithRequiredData: ITarea = {
  id: 5288,
  titulo: 'numeracy metallic adaptation',
};

export const sampleWithPartialData: ITarea = {
  id: 4427,
  titulo: 'now dependency',
  fechaLimite: dayjs('2025-09-09T17:20'),
};

export const sampleWithFullData: ITarea = {
  id: 18003,
  titulo: 'cleaner',
  descripcion: 'into',
  fechaCreacion: dayjs('2025-09-09T18:10'),
  fechaLimite: dayjs('2025-09-09T08:41'),
};

export const sampleWithNewData: NewTarea = {
  titulo: 'utterly furthermore',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
