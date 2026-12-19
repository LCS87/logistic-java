import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/login/login-page').then((m) => m.LoginPage),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell').then((m) => m.Shell),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        loadComponent: () => import('./features/dashboard/dashboard-page').then((m) => m.DashboardPage),
      },
      {
        path: 'recebimentos',
        loadComponent: () => import('./features/recebimento/recebimento-list').then((m) => m.RecebimentoList),
      },
      {
        path: 'recebimentos/:id',
        loadComponent: () => import('./features/recebimento/recebimento-detail').then((m) => m.RecebimentoDetail),
      },
      {
        path: 'armazenagem',
        loadComponent: () => import('./features/armazenagem/armazenagem-list').then((m) => m.ArmazenagemList),
      },
      {
        path: 'estoque',
        loadComponent: () => import('./features/estoque/estoque-page').then((m) => m.EstoquePage),
      },
      {
        path: 'inventario',
        loadComponent: () => import('./features/inventario/inventario-page').then((m) => m.InventarioPage),
      },
      {
        path: 'expedicao',
        loadComponent: () => import('./features/pedido-saida/pedido-saida-list').then((m) => m.PedidoSaidaList),
      },
      {
        path: 'expedicao/:id',
        loadComponent: () => import('./features/pedido-saida/pedido-saida-detail').then((m) => m.PedidoSaidaDetail),
      },
      {
        path: 'produtos',
        loadComponent: () => import('./features/produto/produto-list').then((m) => m.ProdutoList),
      },
      {
        path: 'parceiros',
        loadComponent: () => import('./features/parceiro/parceiro-list').then((m) => m.ParceiroList),
      },
      {
        path: 'armazens',
        loadComponent: () => import('./features/armazem/armazem-list').then((m) => m.ArmazemList),
      },
      {
        path: 'localizacoes',
        loadComponent: () => import('./features/localizacao/localizacao-list').then((m) => m.LocalizacaoList),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
