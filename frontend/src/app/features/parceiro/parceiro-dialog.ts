import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { mensagemErro } from '../../core/api-error';
import { Parceiro, TipoParceiro } from './parceiro.model';
import { ParceiroService } from './parceiro.service';

export interface ParceiroDialogData {
  parceiro?: Parceiro;
}

@Component({
  selector: 'app-parceiro-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCheckboxModule,
  ],
  template: `
    <h2 mat-dialog-title>{{ data.parceiro ? 'Editar parceiro' : 'Novo parceiro' }}</h2>
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <mat-dialog-content>
        <div class="form-grid">
          <mat-form-field appearance="outline">
            <mat-label>Tipo</mat-label>
            <mat-select formControlName="tipo">
              <mat-option value="FORNECEDOR">Fornecedor</mat-option>
              <mat-option value="CLIENTE">Cliente</mat-option>
            </mat-select>
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Documento</mat-label>
            <input matInput formControlName="documento" maxlength="30" placeholder="CNPJ / CPF" />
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
export class ParceiroDialog {
  private readonly service = inject(ParceiroService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialogRef = inject(MatDialogRef<ParceiroDialog>);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly data = inject<ParceiroDialogData>(MAT_DIALOG_DATA);
  protected readonly salvando = signal(false);

  protected readonly form = this.fb.group({
    tipo: [this.data.parceiro?.tipo ?? ('FORNECEDOR' as TipoParceiro), Validators.required],
    nome: [this.data.parceiro?.nome ?? '', [Validators.required, Validators.maxLength(150)]],
    documento: [this.data.parceiro?.documento ?? '', Validators.maxLength(30)],
    ativo: [this.data.parceiro?.ativo ?? true],
  });

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.salvando.set(true);
    const payload = this.form.getRawValue();
    const parceiro = this.data.parceiro;
    const request$ = parceiro
      ? this.service.atualizar(parceiro.id, payload)
      : this.service.criar(payload);

    request$.subscribe({
      next: () => {
        this.snackBar.open(parceiro ? 'Parceiro atualizado' : 'Parceiro criado', 'Fechar', { duration: 3000 });
        this.dialogRef.close(true);
      },
      error: (error: unknown) => {
        this.salvando.set(false);
        this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
      },
    });
  }
}
