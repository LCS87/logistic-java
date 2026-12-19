import { Component, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { mensagemErro } from '../../core/api-error';
import { Parceiro } from '../parceiro/parceiro.model';
import { ParceiroService } from '../parceiro/parceiro.service';
import { Produto } from '../produto/produto.model';
import { ProdutoService } from '../produto/produto.service';
import { PedidoPayload } from './pedido-saida.model';
import { PedidoSaidaService } from './pedido-saida.service';

@Component({
  selector: 'app-pedido-saida-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  template: `
    <h2 mat-dialog-title>Novo pedido de saída</h2>
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <mat-dialog-content>
        <div class="form-grid">
          <mat-form-field appearance="outline" class="span-2">
            <mat-label>Cliente</mat-label>
            <mat-select formControlName="clienteId">
              @for (cliente of clientes(); track cliente.id) {
                <mat-option [value]="cliente.id">{{ cliente.nome }}</mat-option>
              }
            </mat-select>
            @if (form.controls.clienteId.touched && form.controls.clienteId.hasError('required')) {
              <mat-error>Cliente é obrigatório</mat-error>
            }
          </mat-form-field>
        </div>

        <h3 class="section-title">Itens</h3>
        <div formArrayName="itens">
          @for (grupo of itens.controls; track $index; let i = $index) {
            <div class="item-row item-row-pedido" [formGroupName]="i">
              <mat-form-field appearance="outline">
                <mat-label>Produto</mat-label>
                <mat-select formControlName="produtoId">
                  @for (produto of produtos(); track produto.id) {
                    <mat-option [value]="produto.id">{{ produto.sku }} - {{ produto.nome }}</mat-option>
                  }
                </mat-select>
              </mat-form-field>

              <mat-form-field appearance="outline">
                <mat-label>Quantidade</mat-label>
                <input matInput type="number" formControlName="quantidadeSolicitada" min="0.001" step="0.001" />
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
        <button mat-flat-button type="submit" [disabled]="salvando()">Criar pedido</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class PedidoSaidaDialog {
  private readonly service = inject(PedidoSaidaService);
  private readonly clienteService = inject(ParceiroService);
  private readonly produtoService = inject(ProdutoService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialogRef = inject(MatDialogRef<PedidoSaidaDialog>);
  private readonly fb = inject(FormBuilder);

  protected readonly salvando = signal(false);
  protected readonly clientes = signal<Parceiro[]>([]);
  protected readonly produtos = signal<Produto[]>([]);

  protected readonly form = this.fb.group({
    clienteId: [null as number | null, Validators.required],
    itens: this.fb.array([this.novoItem()]),
  });

  constructor() {
    this.clienteService.listar(0, 100).subscribe({
      next: (page) =>
        this.clientes.set(page.content.filter((parceiro) => parceiro.tipo === 'CLIENTE' && parceiro.ativo)),
      error: (error: unknown) => this.erro(error),
    });
    this.produtoService.listar(0, 100).subscribe({
      next: (page) => this.produtos.set(page.content.filter((produto) => produto.ativo)),
      error: (error: unknown) => this.erro(error),
    });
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

    const { clienteId, itens } = this.form.getRawValue();
    if (!clienteId) {
      return;
    }

    const payload: PedidoPayload = {
      clienteId,
      itens: itens.map((item) => ({
        produtoId: item['produtoId'] as number,
        quantidadeSolicitada: Number(item['quantidadeSolicitada']),
      })),
    };

    this.salvando.set(true);
    this.service.criar(payload).subscribe({
      next: (pedido) => this.dialogRef.close(pedido),
      error: (error: unknown) => {
        this.salvando.set(false);
        this.erro(error);
      },
    });
  }

  private novoItem(): FormGroup {
    return this.fb.group({
      produtoId: [null as number | null, Validators.required],
      quantidadeSolicitada: [1, [Validators.required, Validators.min(0.001)]],
    });
  }

  private erro(error: unknown): void {
    this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
  }
}
