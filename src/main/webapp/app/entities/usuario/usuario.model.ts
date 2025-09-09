import dayjs from 'dayjs/esm';

export interface IUsuario {
  id: number;
  nombreCompleto?: string | null;
  correo?: string | null;
  edad?: number | null;
  fechaRegistro?: dayjs.Dayjs | null;
}

export type NewUsuario = Omit<IUsuario, 'id'> & { id: null };
