import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { mensagemErro } from '../../core/api-error';
import { EstoqueSaldo } from '../estoque/estoque.model';
import { EstoqueService } from '../estoque/estoque.service';
import { ArmazenagemDialog } from './armazenagem-dialog';
import { ArmazenagemResultado } from './armazenagem.model';

@Component({
  selector: 'app-armazenagem-list',
  imports: [MatTableModule, MatPaginatorModule, MatButtonModule],
  templateUrl: './armazenagem-list.html',
})
export class ArmazenagemList implements OnInit {
  private readonly estoqueService = inject(EstoqueService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly colunas = ['produto', 'localizacao', 'lote', 'quantidade', 'acoes'];
  protected readonly saldos = signal<EstoqueSaldo[]>([]);
  protected readonly total = signal(0);
  protected readonly pagina = signal(0);
  protected readonly tamanho = signal(10);
  protected readonly carregando = signal(false);

  ngOnInit(): void {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.estoqueService.consultar(undefined, this.pagina(), this.tamanho()).subscribe({
      next: (page) => {
        this.saldos.set(page.content.filter((saldo) => saldo.quantidade > 0));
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

  protected abrir(saldo: EstoqueSaldo): void {
    this.dialog
      .open<ArmazenagemDialog, { saldo: EstoqueSaldo }, ArmazenagemResultado>(ArmazenagemDialog, {
        width: '560px',
        data: { saldo },
      })
      .afterClosed()
      .subscribe((resultado) => {
        if (resultado) {
          this.snackBar.open(
            `${resultado.quantidade} de ${resultado.produtoSku} movido(s) para ${resultado.destinoCodigo}`,
            'Fechar',
            { duration: 4000 },
          );
          this.carregar();
        }
      });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
