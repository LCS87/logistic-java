import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectChange, MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
import { MatTableModule } from '@angular/material/table';
import { mensagemErro } from '../../core/api-error';
import { Localizacao } from '../localizacao/localizacao.model';
import { LocalizacaoService } from '../localizacao/localizacao.service';
import { Produto } from '../produto/produto.model';
import { ProdutoService } from '../produto/produto.service';
import { EstoqueSaldo, Movimentacao, TipoMovimentacao } from './estoque.model';
import { EstoqueService } from './estoque.service';

@Component({
  selector: 'app-estoque-page',
  imports: [
    MatTabsModule,
    MatTableModule,
    MatPaginatorModule,
    MatFormFieldModule,
    MatSelectModule,
    DatePipe,
  ],
  templateUrl: './estoque-page.html',
})
export class EstoquePage implements OnInit {
  private readonly estoqueService = inject(EstoqueService);
  private readonly produtoService = inject(ProdutoService);
  private readonly localizacaoService = inject(LocalizacaoService);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly produtos = signal<Produto[]>([]);
  protected readonly localizacoes = signal<Localizacao[]>([]);
  protected readonly tipos: TipoMovimentacao[] = ['ENTRADA', 'ARMAZENAGEM', 'SAIDA', 'AJUSTE'];

  protected readonly colunasSaldos = ['produto', 'localizacao', 'lote', 'quantidade'];
  protected readonly saldos = signal<EstoqueSaldo[]>([]);
  protected readonly filtroProdutoSaldo = signal<number | null>(null);
  protected readonly filtroLocalizacao = signal<number | null>(null);
  protected readonly totalSaldos = signal(0);
  protected readonly paginaSaldos = signal(0);
  protected readonly tamanhoSaldos = signal(10);

  protected readonly colunasMovimentacoes = [
    'ocorridaEm',
    'tipo',
    'produto',
    'trajeto',
    'lote',
    'quantidade',
    'referencia',
  ];
  protected readonly movimentacoes = signal<Movimentacao[]>([]);
  protected readonly filtroProdutoMov = signal<number | null>(null);
  protected readonly filtroTipo = signal<TipoMovimentacao | null>(null);
  protected readonly totalMovimentacoes = signal(0);
  protected readonly paginaMovimentacoes = signal(0);
  protected readonly tamanhoMovimentacoes = signal(10);

  ngOnInit(): void {
    this.produtoService.listar(0, 100).subscribe({
      next: (page) => this.produtos.set(page.content),
      error: (error: unknown) => this.erro(error),
    });
    this.localizacaoService.listar(0, 100).subscribe({
      next: (page) => this.localizacoes.set(page.content),
      error: (error: unknown) => this.erro(error),
    });
    this.carregarSaldos();
    this.carregarMovimentacoes();
  }

  protected onFiltroProdutoSaldo(event: MatSelectChange): void {
    this.filtroProdutoSaldo.set(event.value);
    this.paginaSaldos.set(0);
    this.carregarSaldos();
  }

  protected onFiltroLocalizacao(event: MatSelectChange): void {
    this.filtroLocalizacao.set(event.value);
    this.paginaSaldos.set(0);
    this.carregarSaldos();
  }

  protected onPageSaldos(event: PageEvent): void {
    this.paginaSaldos.set(event.pageIndex);
    this.tamanhoSaldos.set(event.pageSize);
    this.carregarSaldos();
  }

  protected onFiltroProdutoMov(event: MatSelectChange): void {
    this.filtroProdutoMov.set(event.value);
    this.paginaMovimentacoes.set(0);
    this.carregarMovimentacoes();
  }

  protected onFiltroTipo(event: MatSelectChange): void {
    this.filtroTipo.set(event.value);
    this.paginaMovimentacoes.set(0);
    this.carregarMovimentacoes();
  }

  protected onPageMovimentacoes(event: PageEvent): void {
    this.paginaMovimentacoes.set(event.pageIndex);
    this.tamanhoMovimentacoes.set(event.pageSize);
    this.carregarMovimentacoes();
  }

  protected rotuloTipo(tipo: TipoMovimentacao): string {
    const rotulos: Record<TipoMovimentacao, string> = {
      ENTRADA: 'Entrada',
      ARMAZENAGEM: 'Armazenagem',
      SAIDA: 'Saída',
      AJUSTE: 'Ajuste',
    };
    return rotulos[tipo];
  }

  private carregarSaldos(): void {
    this.estoqueService
      .consultar(
        this.filtroLocalizacao() ?? undefined,
        this.paginaSaldos(),
        this.tamanhoSaldos(),
        this.filtroProdutoSaldo() ?? undefined,
      )
      .subscribe({
        next: (page) => {
          this.saldos.set(page.content);
          this.totalSaldos.set(page.totalElements);
        },
        error: (error: unknown) => this.erro(error),
      });
  }

  private carregarMovimentacoes(): void {
    this.estoqueService
      .listarMovimentacoes({
        produtoId: this.filtroProdutoMov(),
        tipo: this.filtroTipo(),
        page: this.paginaMovimentacoes(),
        size: this.tamanhoMovimentacoes(),
      })
      .subscribe({
        next: (page) => {
          this.movimentacoes.set(page.content);
          this.totalMovimentacoes.set(page.totalElements);
        },
        error: (error: unknown) => this.erro(error),
      });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
