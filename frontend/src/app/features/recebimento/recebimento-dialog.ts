import { Component, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Armazem } from '../armazem/armazem.model';
import { ArmazemService } from '../armazem/armazem.service';
import { Localizacao } from '../localizacao/localizacao.model';
import { LocalizacaoService } from '../localizacao/localizacao.service';
import { Parceiro } from '../parceiro/parceiro.model';
import { ParceiroService } from '../parceiro/parceiro.service';
import { Produto } from '../produto/produto.model';
import { ProdutoService } from '../produto/produto.service';
import { mensagemErro } from '../../core/api-error';
import { RecebimentoPayload } from './recebimento.model';
import { RecebimentoService } from './recebimento.service';

@Component({
  selector: 'app-recebimento-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  template: `
    <h2 mat-dialog-title>Novo recebimento</h2>
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <mat-dialog-content>
        <div class="form-grid">
          <mat-form-field appearance="outline">
            <mat-label>Fornecedor</mat-label>
            <mat-select formControlName="fornecedorId">
              @for (fornecedor of fornecedores(); track fornecedor.id) {
                <mat-option [value]="fornecedor.id">{{ fornecedor.nome }}</mat-option>
              }
            </mat-select>
            @if (form.controls.fornecedorId.touched && form.controls.fornecedorId.hasError('required')) {
              <mat-error>Fornecedor é obrigatório</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Armazém</mat-label>
            <mat-select formControlName="armazemId">
              @for (armazem of armazens(); track armazem.id) {
                <mat-option [value]="armazem.id">{{ armazem.codigo }} - {{ armazem.nome }}</mat-option>
              }
            </mat-select>
            @if (form.controls.armazemId.touched && form.controls.armazemId.hasError('required')) {
              <mat-error>Armazém é obrigatório</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline" class="span-2">
            <mat-label>Localização de doca</mat-label>
            <mat-select formControlName="docaId">
              @for (doca of docas(); track doca.id) {
                <mat-option [value]="doca.id">{{ doca.codigo }}</mat-option>
              }
            </mat-select>
            @if (form.controls.docaId.touched && form.controls.docaId.hasError('required')) {
              <mat-error>Doca é obrigatória</mat-error>
            }
          </mat-form-field>
        </div>

        <h3 class="section-title">Itens</h3>
        <div formArrayName="itens">
          @for (grupo of itens.controls; track $index; let i = $index) {
            <div class="item-row" [formGroupName]="i">
              <mat-form-field appearance="outline">
                <mat-label>Produto</mat-label>
                <mat-select formControlName="produtoId">
                  @for (produto of produtos(); track produto.id) {
                    <mat-option [value]="produto.id">{{ produto.sku }} - {{ produto.nome }}</mat-option>
                  }
                </mat-select>
              </mat-form-field>

              <mat-form-field appearance="outline">
                <mat-label>Lote</mat-label>
                <input matInput formControlName="lote" maxlength="40" />
              </mat-form-field>

              <mat-form-field appearance="outline">
                <mat-label>Qtd. esperada</mat-label>
                <input matInput type="number" formControlName="quantidadeEsperada" min="0.001" step="0.001" />
              </mat-form-field>

              <button
                mat-button
                type="button"
                color="warn"
                [disabled]="itens.length === 1"
                (click)="removerItem(i)"
              >
                Remover
              </button>
            </div>
          }
        </div>

        <button mat-stroked-button type="button" (click)="adicionarItem()">+ Adicionar item</button>
      </mat-dialog-content>

      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Cancelar</button>
        <button mat-flat-button type="submit" [disabled]="salvando()">Registrar recebimento</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class RecebimentoDialog {
  private readonly service = inject(RecebimentoService);
  private readonly parceiroService = inject(ParceiroService);
  private readonly armazemService = inject(ArmazemService);
  private readonly produtoService = inject(ProdutoService);
  private readonly localizacaoService = inject(LocalizacaoService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialogRef = inject(MatDialogRef<RecebimentoDialog>);
  private readonly fb = inject(FormBuilder);

  protected readonly salvando = signal(false);
  protected readonly fornecedores = signal<Parceiro[]>([]);
  protected readonly armazens = signal<Armazem[]>([]);
  protected readonly produtos = signal<Produto[]>([]);
  protected readonly docas = signal<Localizacao[]>([]);

  protected readonly form = this.fb.group({
    fornecedorId: [null as number | null, Validators.required],
    armazemId: [null as number | null, Validators.required],
    docaId: [{ value: null as number | null, disabled: true }, Validators.required],
    itens: this.fb.array([this.novoItem()]),
  });

  constructor() {
    this.parceiroService.listar(0, 100).subscribe({
      next: (page) =>
        this.fornecedores.set(
          page.content.filter((parceiro) => parceiro.tipo === 'FORNECEDOR' && parceiro.ativo),
        ),
      error: (error: unknown) => this.erro(error),
    });

    this.armazemService.listar(0, 100).subscribe({
      next: (page) => this.armazens.set(page.content.filter((armazem) => armazem.ativo)),
      error: (error: unknown) => this.erro(error),
    });

    this.produtoService.listar(0, 100).subscribe({
      next: (page) => this.produtos.set(page.content.filter((produto) => produto.ativo)),
      error: (error: unknown) => this.erro(error),
    });

    this.form.controls.armazemId.valueChanges.subscribe((armazemId) =>
      this.carregarDocas(armazemId),
    );
  }

  protected get itens(): FormArray {
    return this.form.controls.itens;
  }

  protected adicionarItem(): void {
    this.itens.push(this.novoItem());
  }

  protected removerItem(index: number): void {
    if (this.itens.length > 1) {
      this.itens.removeAt(index);
    }
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { fornecedorId, armazemId, docaId, itens } = this.form.getRawValue();
    if (!fornecedorId || !armazemId || !docaId) {
      return;
    }

    const payload: RecebimentoPayload = {
      fornecedorId,
      armazemId,
      docaId,
      itens: itens.map((item) => ({
        produtoId: item['produtoId'] as number,
        lote: (item['lote'] as string | null) ?? '',
        quantidadeEsperada: Number(item['quantidadeEsperada']),
      })),
    };

    this.salvando.set(true);
    this.service.criar(payload).subscribe({
      next: (recebimento) => {
        this.snackBar.open('Recebimento registrado', 'Fechar', { duration: 3000 });
        this.dialogRef.close(recebimento);
      },
      error: (error: unknown) => {
        this.salvando.set(false);
        this.erro(error);
      },
    });
  }

  private novoItem(): FormGroup {
    return this.fb.group({
      produtoId: [null as number | null, Validators.required],
      lote: [''],
      quantidadeEsperada: [1, [Validators.required, Validators.min(0.001)]],
    });
  }

  private carregarDocas(armazemId: number | null): void {
    const doca = this.form.controls.docaId;
    doca.reset();
    this.docas.set([]);

    if (!armazemId) {
      doca.disable();
      return;
    }

    doca.enable();
    this.localizacaoService.listar(0, 100, armazemId).subscribe({
      next: (page) => this.docas.set(page.content.filter((localizacao) => localizacao.ativo)),
      error: (error: unknown) => this.erro(error),
    });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
