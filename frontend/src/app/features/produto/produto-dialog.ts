import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { mensagemErro } from '../../core/api-error';
import { Produto } from './produto.model';
import { ProdutoService } from './produto.service';

export interface ProdutoDialogData {
  produto?: Produto;
}

@Component({
  selector: 'app-produto-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatCheckboxModule,
  ],
  template: `
    <h2 mat-dialog-title>{{ data.produto ? 'Editar produto' : 'Novo produto' }}</h2>
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <mat-dialog-content>
        <div class="form-grid">
          <mat-form-field appearance="outline">
            <mat-label>SKU</mat-label>
            <input matInput formControlName="sku" maxlength="50" />
            @if (form.controls.sku.touched && form.controls.sku.hasError('required')) {
              <mat-error>SKU é obrigatório</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Unidade</mat-label>
            <input matInput formControlName="unidade" maxlength="10" placeholder="UN" />
            @if (form.controls.unidade.touched && form.controls.unidade.hasError('required')) {
              <mat-error>Unidade é obrigatória</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline" class="span-2">
            <mat-label>Nome</mat-label>
            <input matInput formControlName="nome" maxlength="150" />
            @if (form.controls.nome.touched && form.controls.nome.hasError('required')) {
              <mat-error>Nome é obrigatório</mat-error>
            }
          </mat-form-field>

          <mat-checkbox formControlName="ativo" class="span-2">Ativo</mat-checkbox>
        </div>
      </mat-dialog-content>

      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Cancelar</button>
        <button mat-flat-button type="submit" [disabled]="salvando()">Salvar</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class ProdutoDialog {
  private readonly service = inject(ProdutoService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialogRef = inject(MatDialogRef<ProdutoDialog>);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly data = inject<ProdutoDialogData>(MAT_DIALOG_DATA);
  protected readonly salvando = signal(false);

  protected readonly form = this.fb.group({
    sku: [this.data.produto?.sku ?? '', [Validators.required, Validators.maxLength(50)]],
    nome: [this.data.produto?.nome ?? '', [Validators.required, Validators.maxLength(150)]],
    unidade: [this.data.produto?.unidade ?? 'UN', [Validators.required, Validators.maxLength(10)]],
    ativo: [this.data.produto?.ativo ?? true],
  });

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.salvando.set(true);
    const payload = this.form.getRawValue();
    const produto = this.data.produto;
    const request$ = produto
      ? this.service.atualizar(produto.id, payload)
      : this.service.criar(payload);

    request$.subscribe({
      next: () => {
        this.snackBar.open(produto ? 'Produto atualizado' : 'Produto criado', 'Fechar', { duration: 3000 });
        this.dialogRef.close(true);
      },
      error: (error: unknown) => {
        this.salvando.set(false);
        this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
      },
    });
  }
}
