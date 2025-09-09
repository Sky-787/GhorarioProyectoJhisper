import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'miappApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'usuario',
    data: { pageTitle: 'miappApp.usuario.home.title' },
    loadChildren: () => import('./usuario/usuario.routes'),
  },
  {
    path: 'estado-tarea',
    data: { pageTitle: 'miappApp.estadoTarea.home.title' },
    loadChildren: () => import('./estado-tarea/estado-tarea.routes'),
  },
  {
    path: 'tarea',
    data: { pageTitle: 'miappApp.tarea.home.title' },
    loadChildren: () => import('./tarea/tarea.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
