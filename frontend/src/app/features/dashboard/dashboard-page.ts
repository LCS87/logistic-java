import { Component, OnInit, inject, signal } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { mensagemErro } from '../../core/api-error';
import { DashboardResumo } from './dashboard.model';
import { DashboardService } from './dashboard.service';

@Component({
  selector: 'app-dashboard-page',
  imports: [],
  templateUrl: './dashboard-page.html',
})
export class DashboardPage implements OnInit {
  private readonly service = inject(DashboardService);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly resumo = signal<DashboardResumo | null>(null);

  ngOnInit(): void {
    this.service.buscar().subscribe({
      next: (resumo) => this.resumo.set(resumo),
      error: (error: unknown) =>
        this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 }),
    });
  }
}
