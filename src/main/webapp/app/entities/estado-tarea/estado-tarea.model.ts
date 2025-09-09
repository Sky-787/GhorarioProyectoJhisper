export interface IEstadoTarea {
  id: number;
  nombre?: string | null;
}

export type NewEstadoTarea = Omit<IEstadoTarea, 'id'> & { id: null };
