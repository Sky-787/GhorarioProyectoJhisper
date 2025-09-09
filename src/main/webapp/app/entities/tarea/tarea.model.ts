import dayjs from 'dayjs/esm';

export interface ITarea {
  id: number;
  titulo?: string | null;
  descripcion?: string | null;
  fechaCreacion?: dayjs.Dayjs | null;
  fechaLimite?: dayjs.Dayjs | null;
}

export type NewTarea = Omit<ITarea, 'id'> & { id: null };
