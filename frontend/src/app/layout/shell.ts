import { Component, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-shell',
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
    MatButtonModule,
  ],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell {
  private readonly auth = inject(AuthService);

  protected readonly menuAberto = signal(true);
  protected readonly nome = this.auth.nome;
  protected readonly perfil = this.auth.perfil;
  protected readonly links = computed(() => {
    const links = [
      { path: '/dashboard', label: 'Dashboard' },
      { path: '/recebimentos', label: 'Recebimentos' },
      { path: '/armazenagem', label: 'Armazenagem' },
      { path: '/estoque', label: 'Estoque' },
      { path: '/inventario', label: 'Inventário' },
      { path: '/expedicao', label: 'Expedição' },
    ];
    if (this.auth.isAdmin()) {
      links.push(
        { path: '/produtos', label: 'Produtos' },
        { path: '/parceiros', label: 'Parceiros' },
        { path: '/armazens', label: 'Armazéns' },
        { path: '/localizacoes', label: 'Localizações' },
      );
    }
    return links;
  });

  protected sair(): void {
    this.auth.logout();
  }
}
