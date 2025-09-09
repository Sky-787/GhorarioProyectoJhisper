import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import TareaResolve from './route/tarea-routing-resolve.service';

const tareaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/tarea.component').then(m => m.TareaComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/tarea-detail.component').then(m => m.TareaDetailComponent),
    resolve: {
      tarea: TareaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/tarea-update.component').then(m => m.TareaUpdateComponent),
    resolve: {
      tarea: TareaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/tarea-update.component').then(m => m.TareaUpdateComponent),
    resolve: {
      tarea: TareaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default tareaRoute;
