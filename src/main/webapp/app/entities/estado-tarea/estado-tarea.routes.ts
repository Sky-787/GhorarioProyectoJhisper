import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import EstadoTareaResolve from './route/estado-tarea-routing-resolve.service';

const estadoTareaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/estado-tarea.component').then(m => m.EstadoTareaComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/estado-tarea-detail.component').then(m => m.EstadoTareaDetailComponent),
    resolve: {
      estadoTarea: EstadoTareaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/estado-tarea-update.component').then(m => m.EstadoTareaUpdateComponent),
    resolve: {
      estadoTarea: EstadoTareaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/estado-tarea-update.component').then(m => m.EstadoTareaUpdateComponent),
    resolve: {
      estadoTarea: EstadoTareaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default estadoTareaRoute;
