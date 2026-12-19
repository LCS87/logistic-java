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
import { Pedido, PedidoResumo, PedidoStatus } from './pedido-saida.model';
import { PedidoSaidaService } from './pedido-saida.service';
import { PedidoSaidaDialog } from './pedido-saida-dialog';
import { PEDIDO_STATUS_LABEL, classePedidoStatus } from './pedido-status';

@Component({
  selector: 'app-pedido-saida-list',
  imports: [
    MatTableModule,
    MatPaginatorModule,
    MatButtonModule,
    MatFormFieldModule,
    MatSelectModule,
    RouterLink,
    DatePipe,
  ],
  templateUrl: './pedido-saida-list.html',
})
export class PedidoSaidaList implements OnInit {
  private readonly service = inject(PedidoSaidaService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly router = inject(Router);

  protected readonly colunas = ['id', 'cliente', 'status', 'criadoEm', 'acoes'];
  protected readonly pedidos = signal<PedidoResumo[]>([]);
  protected readonly statusOpcoes = Object.keys(PEDIDO_STATUS_LABEL) as PedidoStatus[];
  protected readonly filtroStatus = signal<PedidoStatus | null>(null);
  protected readonly total = signal(0);
  protected readonly pagina = signal(0);
  protected readonly tamanho = signal(10);
  protected readonly carregando = signal(false);

  protected readonly labelStatus = (status: PedidoStatus) => PEDIDO_STATUS_LABEL[status];
  protected readonly classeStatus = classePedidoStatus;

  ngOnInit(): void {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.service.listar(this.pagina(), this.tamanho(), this.filtroStatus()).subscribe({
      next: (page) => {
        this.pedidos.set(page.content);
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
      .open<PedidoSaidaDialog, unknown, Pedido>(PedidoSaidaDialog, { width: '720px', maxWidth: '95vw' })
      .afterClosed()
      .subscribe((pedido) => {
        if (pedido) {
          this.router.navigate(['/expedicao', pedido.id]);
        }
      });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
