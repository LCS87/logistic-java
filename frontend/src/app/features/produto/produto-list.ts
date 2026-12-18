import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { mensagemErro } from '../../core/api-error';
import { ConfirmDialog } from '../../shared/confirm-dialog';
import { Produto } from './produto.model';
import { ProdutoDialog } from './produto-dialog';
import { ProdutoService } from './produto.service';

@Component({
  selector: 'app-produto-list',
  imports: [MatTableModule, MatPaginatorModule, MatButtonModule],
  templateUrl: './produto-list.html',
})
export class ProdutoList implements OnInit {
  private readonly service = inject(ProdutoService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly colunas = ['sku', 'nome', 'unidade', 'ativo', 'acoes'];
  protected readonly produtos = signal<Produto[]>([]);
  protected readonly total = signal(0);
  protected readonly pagina = signal(0);
  protected readonly tamanho = signal(10);
  protected readonly carregando = signal(false);

  ngOnInit(): void {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.service.listar(this.pagina(), this.tamanho()).subscribe({
      next: (page) => {
        this.produtos.set(page.content);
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

  protected novo(): void {
    this.abrir();
  }

  protected editar(produto: Produto): void {
    this.abrir(produto);
  }

  protected inativar(produto: Produto): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          titulo: 'Inativar produto',
          mensagem: `Inativar o produto ${produto.nome}? Ele deixa de aparecer nas operações.`,
        },
      })
      .afterClosed()
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.service.inativar(produto.id).subscribe({
          next: () => {
            this.snackBar.open('Produto inativado', 'Fechar', { duration: 3000 });
            this.carregar();
          },
          error: (error: unknown) => this.erro(error),
        });
      });
  }

  private abrir(produto?: Produto): void {
    this.dialog
      .open(ProdutoDialog, { width: '520px', data: { produto } })
      .afterClosed()
      .subscribe((salvou) => {
        if (salvou) {
          this.carregar();
        }
      });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
