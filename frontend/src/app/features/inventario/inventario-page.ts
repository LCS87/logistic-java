import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { mensagemErro } from '../../core/api-error';
import { EstoqueService } from '../estoque/estoque.service';
import { Localizacao } from '../localizacao/localizacao.model';
import { LocalizacaoService } from '../localizacao/localizacao.service';
import { Produto } from '../produto/produto.model';
import { ProdutoService } from '../produto/produto.service';
import { InventarioResultado } from './inventario.model';
import { InventarioService } from './inventario.service';

@Component({
  selector: 'app-inventario-page',
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  templateUrl: './inventario-page.html',
})
export class InventarioPage implements OnInit {
  private readonly service = inject(InventarioService);
  private readonly estoqueService = inject(EstoqueService);
  private readonly produtoService = inject(ProdutoService);
  private readonly localizacaoService = inject(LocalizacaoService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly fb = inject(FormBuilder);

  protected readonly produtos = signal<Produto[]>([]);
  protected readonly localizacoes = signal<Localizacao[]>([]);
  protected readonly saldoAtual = signal<number | null>(null);
  protected readonly resultado = signal<InventarioResultado | null>(null);
  protected readonly salvando = signal(false);

  protected readonly form = this.fb.group({
    produtoId: [null as number | null, Validators.required],
    localizacaoId: [null as number | null, Validators.required],
    lote: [''],
    quantidadeContada: [null as number | null, [Validators.required, Validators.min(0)]],
    justificativa: ['', [Validators.required, Validators.maxLength(500)]],
  });

  constructor() {
    this.produtoService.listar(0, 100).subscribe({
      next: (page) => this.produtos.set(page.content.filter((produto) => produto.ativo)),
      error: (error: unknown) => this.erro(error),
    });
    this.localizacaoService.listar(0, 100).subscribe({
      next: (page) => this.localizacoes.set(page.content.filter((localizacao) => localizacao.ativo)),
      error: (error: unknown) => this.erro(error),
    });
  }

  ngOnInit(): void {
    this.form.controls.produtoId.valueChanges.subscribe(() => this.consultarSaldo());
    this.form.controls.localizacaoId.valueChanges.subscribe(() => this.consultarSaldo());
    this.form.controls.lote.valueChanges.subscribe(() => this.consultarSaldo());
  }

  protected consultarSaldo(): void {
    const { produtoId, localizacaoId, lote } = this.form.getRawValue();
    this.saldoAtual.set(null);
    if (!produtoId || !localizacaoId) {
      return;
    }

    this.estoqueService.consultar(localizacaoId, 0, 100, produtoId).subscribe({
      next: (page) => {
        const loteNormalizado = (lote ?? '').trim();
        const saldo = page.content.find((item) => item.lote === loteNormalizado);
        this.saldoAtual.set(saldo?.quantidade ?? 0);
      },
      error: (error: unknown) => this.erro(error),
    });
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { produtoId, localizacaoId, lote, quantidadeContada, justificativa } = this.form.getRawValue();
    if (!produtoId || !localizacaoId || quantidadeContada === null || !justificativa) {
      return;
    }

    this.salvando.set(true);
    this.service
      .ajustar({
        produtoId,
        localizacaoId,
        lote: (lote ?? '').trim(),
        quantidadeContada: Number(quantidadeContada),
        justificativa: justificativa.trim(),
      })
      .subscribe({
        next: (resultado) => {
          this.salvando.set(false);
          this.resultado.set(resultado);
          this.form.controls.justificativa.reset('');
          this.form.controls.quantidadeContada.reset();
          this.consultarSaldo();
          this.snackBar.open('Ajuste registrado', 'Fechar', { duration: 3000 });
        },
        error: (error: unknown) => {
          this.salvando.set(false);
          this.erro(error);
        },
      });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
