import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectChange, MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { Armazem } from '../armazem/armazem.model';
import { ArmazemService } from '../armazem/armazem.service';
import { mensagemErro } from '../../core/api-error';
import { ConfirmDialog } from '../../shared/confirm-dialog';
import { Localizacao } from './localizacao.model';
import { LocalizacaoDialog } from './localizacao-dialog';
import { LocalizacaoService } from './localizacao.service';

@Component({
  selector: 'app-localizacao-list',
  imports: [MatTableModule, MatPaginatorModule, MatButtonModule, MatFormFieldModule, MatSelectModule],
  templateUrl: './localizacao-list.html',
})
export class LocalizacaoList implements OnInit {
  private readonly service = inject(LocalizacaoService);
  private readonly armazemService = inject(ArmazemService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly colunas = ['codigo', 'armazem', 'capacidade', 'ativo', 'acoes'];
  protected readonly localizacoes = signal<Localizacao[]>([]);
  protected readonly armazens = signal<Armazem[]>([]);
  protected readonly filtroArmazem = signal<number | null>(null);
  protected readonly total = signal(0);
  protected readonly pagina = signal(0);
  protected readonly tamanho = signal(10);
  protected readonly carregando = signal(false);

  ngOnInit(): void {
    this.carregarArmazens();
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.service.listar(this.pagina(), this.tamanho(), this.filtroArmazem()).subscribe({
      next: (page) => {
        this.localizacoes.set(page.content);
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
    this.filtroArmazem.set(event.value);
    this.pagina.set(0);
    this.carregar();
  }

  protected nova(): void {
    this.abrir();
  }

  protected editar(localizacao: Localizacao): void {
    this.abrir(localizacao);
  }

  protected inativar(localizacao: Localizacao): void {
    this.dialog
      .open(ConfirmDialog, {
        data: {
          titulo: 'Inativar localização',
          mensagem: `Inativar a localização ${localizacao.codigo}? Ela deixa de ser usada na armazenagem.`,
        },
      })
      .afterClosed()
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.service.inativar(localizacao.id).subscribe({
          next: () => {
            this.snackBar.open('Localização inativada', 'Fechar', { duration: 3000 });
            this.carregar();
          },
          error: (error: unknown) => this.erro(error),
        });
      });
  }

  private abrir(localizacao?: Localizacao): void {
    this.dialog
      .open(LocalizacaoDialog, { width: '560px', data: { localizacao } })
      .afterClosed()
      .subscribe((salvou) => {
        if (salvou) {
          this.carregar();
        }
      });
  }

  private carregarArmazens(): void {
    this.armazemService.listar(0, 100).subscribe({
      next: (page) => this.armazens.set(page.content),
      error: (error: unknown) => this.erro(error),
    });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
