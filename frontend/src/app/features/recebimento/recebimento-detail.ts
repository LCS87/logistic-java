import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { mensagemErro } from '../../core/api-error';
import { ConfirmDialog } from '../../shared/confirm-dialog';
import { EstoqueSaldo } from '../estoque/estoque.model';
import { EstoqueService } from '../estoque/estoque.service';
import { Recebimento, RecebimentoItem, RecebimentoStatus } from './recebimento.model';
import { RecebimentoService } from './recebimento.service';
import { STATUS_LABEL, classeStatus } from './status-ui';

@Component({
  selector: 'app-recebimento-detail',
  imports: [
    MatTableModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    RouterLink,
    DatePipe,
  ],
  templateUrl: './recebimento-detail.html',
})
export class RecebimentoDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(RecebimentoService);
  private readonly estoqueService = inject(EstoqueService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly id = Number(this.route.snapshot.paramMap.get('id'));
  protected readonly recebimento = signal<Recebimento | null>(null);
  protected readonly saldoDoca = signal<EstoqueSaldo[]>([]);
  protected readonly colunasItens = ['produto', 'lote', 'esperada', 'conferida', 'acoes'];
  protected readonly colunasSaldo = ['produto', 'lote', 'quantidade'];

  protected readonly labelStatus = (status: RecebimentoStatus) => STATUS_LABEL[status];
  protected readonly classeStatus = classeStatus;

  ngOnInit(): void {
    this.carregar();
  }

  protected conferir(item: RecebimentoItem, quantidade: string): void {
    const valor = Number(quantidade);
    if (quantidade === '' || Number.isNaN(valor) || valor < 0) {
      this.snackBar.open('Informe uma quantidade conferida válida', 'Fechar', { duration: 4000 });
      return;
    }

    this.service.conferir(this.id, item.id, valor).subscribe({
      next: (recebimento) => this.recebimento.set(recebimento),
      error: (error: unknown) => this.erro(error),
    });
  }

  protected concluir(): void {
    const recebimento = this.recebimento();
    if (!recebimento) {
      return;
    }

    this.dialog
      .open(ConfirmDialog, {
        data: {
          titulo: 'Concluir recebimento',
          mensagem: 'O saldo conferido será lançado na doca e o recebimento não poderá mais ser alterado. Deseja concluir?',
        },
      })
      .afterClosed()
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.service.concluir(recebimento.id).subscribe({
          next: (atualizado) => {
            this.recebimento.set(atualizado);
            this.snackBar.open('Recebimento concluído e estoque atualizado', 'Fechar', { duration: 4000 });
            this.carregarSaldoDoca(atualizado.docaId);
          },
          error: (error: unknown) => this.erro(error),
        });
      });
  }

  protected cancelar(): void {
    const recebimento = this.recebimento();
    if (!recebimento) {
      return;
    }

    this.dialog
      .open(ConfirmDialog, {
        data: { titulo: 'Cancelar recebimento', mensagem: 'Cancelar este recebimento? Ele não poderá ser concluído depois.' },
      })
      .afterClosed()
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.service.cancelar(recebimento.id).subscribe({
          next: (atualizado) => {
            this.recebimento.set(atualizado);
            this.snackBar.open('Recebimento cancelado', 'Fechar', { duration: 3000 });
          },
          error: (error: unknown) => this.erro(error),
        });
      });
  }

  protected pendentes(): number {
    return this.recebimento()?.itens.filter((item) => item.quantidadeConferida === null).length ?? 0;
  }

  private carregar(): void {
    this.service.buscar(this.id).subscribe({
      next: (recebimento) => {
        this.recebimento.set(recebimento);
        this.carregarSaldoDoca(recebimento.docaId);
      },
      error: (error: unknown) => this.erro(error),
    });
  }

  private carregarSaldoDoca(docaId: number): void {
    this.estoqueService.consultar(docaId, 0, 50).subscribe({
      next: (page) => this.saldoDoca.set(page.content),
      error: (error: unknown) => this.erro(error),
    });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
