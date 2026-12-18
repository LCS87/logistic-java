import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { mensagemErro } from '../../core/api-error';
import { ConfirmDialog } from '../../shared/confirm-dialog';
import { Parceiro } from './parceiro.model';
import { ParceiroDialog } from './parceiro-dialog';
import { ParceiroService } from './parceiro.service';

@Component({
  selector: 'app-parceiro-list',
  imports: [MatTableModule, MatPaginatorModule, MatButtonModule],
  templateUrl: './parceiro-list.html',
})
export class ParceiroList implements OnInit {
  private readonly service = inject(ParceiroService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly colunas = ['tipo', 'nome', 'documento', 'ativo', 'acoes'];
  protected readonly parceiros = signal<Parceiro[]>([]);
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
        this.parceiros.set(page.content);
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

  protected editar(parceiro: Parceiro): void {
    this.abrir(parceiro);
  }

  protected inativar(parceiro: Parceiro): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          titulo: 'Inativar parceiro',
          mensagem: `Inativar ${parceiro.nome}? Ele deixa de aparecer nas operações.`,
        },
      })
      .afterClosed()
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.service.inativar(parceiro.id).subscribe({
          next: () => {
            this.snackBar.open('Parceiro inativado', 'Fechar', { duration: 3000 });
            this.carregar();
          },
          error: (error: unknown) => this.erro(error),
        });
      });
  }

  private abrir(parceiro?: Parceiro): void {
    this.dialog
      .open(ParceiroDialog, { width: '520px', data: { parceiro } })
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
