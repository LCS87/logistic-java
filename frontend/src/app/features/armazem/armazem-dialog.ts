import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { mensagemErro } from '../../core/api-error';
import { Armazem } from './armazem.model';
import { ArmazemService } from './armazem.service';

export interface ArmazemDialogData {
  armazem?: Armazem;
}

@Component({
  selector: 'app-armazem-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatCheckboxModule,
  ],
  template: `
    <h2 mat-dialog-title>{{ data.armazem ? 'Editar armazém' : 'Novo armazém' }}</h2>
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <mat-dialog-content>
        <div class="form-grid">
          <mat-form-field appearance="outline" class="span-2">
            <mat-label>Código</mat-label>
            <input matInput formControlName="codigo" maxlength="20" placeholder="ARM-01" />
            @if (form.controls.codigo.touched && form.controls.codigo.hasError('required')) {
              <mat-error>Código é obrigatório</mat-error>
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
export class ArmazemDialog {
  private readonly service = inject(ArmazemService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialogRef = inject(MatDialogRef<ArmazemDialog>);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly data = inject<ArmazemDialogData>(MAT_DIALOG_DATA);
  protected readonly salvando = signal(false);

  protected readonly form = this.fb.group({
    codigo: [this.data.armazem?.codigo ?? '', [Validators.required, Validators.maxLength(20)]],
    nome: [this.data.armazem?.nome ?? '', [Validators.required, Validators.maxLength(150)]],
    ativo: [this.data.armazem?.ativo ?? true],
  });

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.salvando.set(true);
    const payload = this.form.getRawValue();
    const armazem = this.data.armazem;
    const request$ = armazem
      ? this.service.atualizar(armazem.id, payload)
      : this.service.criar(payload);

    request$.subscribe({
      next: () => {
        this.snackBar.open(armazem ? 'Armazém atualizado' : 'Armazém criado', 'Fechar', { duration: 3000 });
        this.dialogRef.close(true);
      },
      error: (error: unknown) => {
        this.salvando.set(false);
        this.snackBar.open(mensagemErro(error), 'Fechar', { duration: 5000 });
      },
    });
  }
}
