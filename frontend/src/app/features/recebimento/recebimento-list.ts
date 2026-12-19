import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectChange, MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { Router, RouterLink } from '@angular/router';
import { mensagemErro } from '../../core/api-error';
import { Recebimento, RecebimentoResumo, RecebimentoStatus } from './recebimento.model';
import { RecebimentoService } from './recebimento.service';
import { RecebimentoDialog } from './recebimento-dialog';
import { STATUS_LABEL, classeStatus } from './status-ui';

@Component({
  selector: 'app-recebimento-list',
  imports: [
    MatTableModule,
    MatPaginatorModule,
    MatButtonModule,
    MatFormFieldModule,
    MatSelectModule,
    RouterLink,
    DatePipe,
  ],
  templateUrl: './recebimento-list.html',
})
export class RecebimentoList implements OnInit {
  private readonly service = inject(RecebimentoService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly router = inject(Router);

  protected readonly colunas = ['id', 'fornecedor', 'destino', 'status', 'criadoEm', 'acoes'];
  protected readonly recebimentos = signal<RecebimentoResumo[]>([]);
  protected readonly statusOpcoes = Object.keys(STATUS_LABEL) as RecebimentoStatus[];
  protected readonly filtroStatus = signal<RecebimentoStatus | null>(null);
  protected readonly total = signal(0);
  protected readonly pagina = signal(0);
  protected readonly tamanho = signal(10);
  protected readonly carregando = signal(false);

  protected readonly labelStatus = (status: RecebimentoStatus) => STATUS_LABEL[status];
  protected readonly classeStatus = classeStatus;

  ngOnInit(): void {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.service.listar(this.pagina(), this.tamanho(), this.filtroStatus()).subscribe({
      next: (page) => {
        this.recebimentos.set(page.content);
        this.total.set(page.totalElements);
        this.carregando.set(false);
      },
      error: (error: unknown) => {
        this.carregando.set(false);
        this.erro(error);
      },
    });
  }

  protected onPage(event: PageEvent): void {
    this.pagina.set(event.pageIndex);
    this.tamanho.set(event.pageSize);
    this.carregar();
  }

  protected onFiltro(event: MatSelectChange): void {
    this.filtroStatus.set(event.value);
    this.pagina.set(0);
    this.carregar();
  }

  protected novo(): void {
    this.dialog
      .open<RecebimentoDialog, unknown, Recebimento>(RecebimentoDialog, { width: '760px', maxWidth: '95vw' })
      .afterClosed()
      .subscribe((recebimento) => {
        if (recebimento) {
          this.router.navigate(['/recebimentos', recebimento.id]);
        }
      });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
