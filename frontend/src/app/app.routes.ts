import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'recebimentos' },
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
  { path: '**', redirectTo: 'produtos' },
];
