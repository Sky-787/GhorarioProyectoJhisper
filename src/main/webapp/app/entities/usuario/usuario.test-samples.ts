import dayjs from 'dayjs/esm';

import { IUsuario, NewUsuario } from './usuario.model';

export const sampleWithRequiredData: IUsuario = {
  id: 23732,
  nombreCompleto: 'though phew',
  correo: 'selfishly deliberately dandelion',
};

export const sampleWithPartialData: IUsuario = {
  id: 17688,
  nombreCompleto: 'except',
  correo: 'bravely',
  fechaRegistro: dayjs('2025-09-09T03:26'),
};

export const sampleWithFullData: IUsuario = {
  id: 32608,
  nombreCompleto: 'outlaw lest',
  correo: 'nocturnal yum up',
  edad: 1977,
  fechaRegistro: dayjs('2025-09-09T01:04'),
};

export const sampleWithNewData: NewUsuario = {
  nombreCompleto: 'beside pish strait',
  correo: 'programme electrify',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
