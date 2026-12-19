import { Component, signal } from '@angular/core';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
  ],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  protected readonly menuAberto = signal(true);
  protected readonly links = [
    { path: '/recebimentos', label: 'Recebimentos' },
    { path: '/armazenagem', label: 'Armazenagem' },
    { path: '/estoque', label: 'Estoque' },
    { path: '/expedicao', label: 'Expedição' },
    { path: '/produtos', label: 'Produtos' },
    { path: '/parceiros', label: 'Parceiros' },
    { path: '/armazens', label: 'Armazéns' },
    { path: '/localizacoes', label: 'Localizações' },
  ];
}
