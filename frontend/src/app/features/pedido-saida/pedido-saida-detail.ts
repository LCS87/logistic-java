import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { mensagemErro } from '../../core/api-error';
import { ConfirmDialog } from '../../shared/confirm-dialog';
import { Pedido, PedidoStatus } from './pedido-saida.model';
import { PedidoSaidaService } from './pedido-saida.service';
import { ExpedirDialog } from './expedir-dialog';
import { PEDIDO_STATUS_LABEL, classePedidoStatus } from './pedido-status';

@Component({
  selector: 'app-pedido-saida-detail',
  imports: [MatTableModule, MatButtonModule, RouterLink, DatePipe],
  templateUrl: './pedido-saida-detail.html',
})
export class PedidoSaidaDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(PedidoSaidaService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly id = Number(this.route.snapshot.paramMap.get('id'));
  protected readonly pedido = signal<Pedido | null>(null);
  protected readonly colunas = ['produto', 'solicitada', 'separada'];

  protected readonly labelStatus = (status: PedidoStatus) => PEDIDO_STATUS_LABEL[status];
  protected readonly classeStatus = classePedidoStatus;

  ngOnInit(): void {
    this.carregar();
  }

  protected separar(): void {
    const pedido = this.pedido();
    if (!pedido) {
      return;
    }

    this.dialog
      .open(ConfirmDialog, {
        data: {
          titulo: 'Separar pedido',
          mensagem: 'Os itens serão separados e o saldo correspondente será baixado do estoque. Deseja continuar?',
        },
      })
      .afterClosed()
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.service.separar(pedido.id).subscribe({
          next: (atualizado) => {
            this.pedido.set(atualizado);
            this.snackBar.open('Pedido separado e estoque baixado', 'Fechar', { duration: 4000 });
          },
          error: (error: unknown) => this.erro(error),
        });
      });
  }

  protected expedir(): void {
    const pedido = this.pedido();
    if (!pedido) {
      return;
    }

    this.dialog
      .open<ExpedirDialog, { pedidoId: number }, { transportadora: string; placa: string }>(ExpedirDialog, {
        width: '480px',
        data: { pedidoId: pedido.id },
      })
      .afterClosed()
      .subscribe((payload) => {
        if (!payload) {
          return;
        }
        this.service.expedir(pedido.id, payload).subscribe({
          next: (atualizado) => {
            this.pedido.set(atualizado);
            this.snackBar.open('Pedido expedido', 'Fechar', { duration: 4000 });
          },
          error: (error: unknown) => this.erro(error),
        });
      });
  }

  private carregar(): void {
    this.service.buscar(this.id).subscribe({
      next: (pedido) => this.pedido.set(pedido),
      error: (error: unknown) => this.erro(error),
    });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
