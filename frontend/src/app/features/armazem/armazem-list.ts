import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { mensagemErro } from '../../core/api-error';
import { ConfirmDialog } from '../../shared/confirm-dialog';
import { Armazem } from './armazem.model';
import { ArmazemDialog } from './armazem-dialog';
import { ArmazemService } from './armazem.service';

@Component({
  selector: 'app-armazem-list',
  imports: [MatTableModule, MatPaginatorModule, MatButtonModule],
  templateUrl: './armazem-list.html',
})
export class ArmazemList implements OnInit {
  private readonly service = inject(ArmazemService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly colunas = ['codigo', 'nome', 'ativo', 'acoes'];
  protected readonly armazens = signal<Armazem[]>([]);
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
        this.armazens.set(page.content);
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

  protected editar(armazem: Armazem): void {
    this.abrir(armazem);
  }

  protected inativar(armazem: Armazem): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          titulo: 'Inativar armazém',
          mensagem: `Inativar o armazém ${armazem.nome}? Novas localizações não poderão ser criadas nele.`,
        },
      })
      .afterClosed()
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.service.inativar(armazem.id).subscribe({
          next: () => {
            this.snackBar.open('Armazém inativado', 'Fechar', { duration: 3000 });
            this.carregar();
          },
          error: (error: unknown) => this.erro(error),
        });
      });
  }

  private abrir(armazem?: Armazem): void {
    this.dialog
      .open(ArmazemDialog, { width: '480px', data: { armazem } })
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
