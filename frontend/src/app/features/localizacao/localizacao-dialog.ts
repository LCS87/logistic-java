import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Armazem } from '../armazem/armazem.model';
import { ArmazemService } from '../armazem/armazem.service';
import { mensagemErro } from '../../core/api-error';
import { Localizacao } from './localizacao.model';
import { LocalizacaoService } from './localizacao.service';

export interface LocalizacaoDialogData {
  localizacao?: Localizacao;
}

@Component({
  selector: 'app-localizacao-dialog',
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
    <h2 mat-dialog-title>{{ data.localizacao ? 'Editar localização' : 'Nova localização' }}</h2>
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <mat-dialog-content>
        <div class="form-grid">
          <mat-form-field appearance="outline">
            <mat-label>Código</mat-label>
            <input matInput formControlName="codigo" maxlength="30" placeholder="A-01-02" />
            @if (form.controls.codigo.touched && form.controls.codigo.hasError('required')) {
              <mat-error>Código é obrigatório</mat-error>
            }
            @if (form.controls.codigo.touched && form.controls.codigo.hasError('pattern')) {
              <mat-error>Use o formato A-01-02</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Armazém</mat-label>
            <mat-select formControlName="armazemId">
              @for (armazem of armazens(); track armazem.id) {
                <mat-option [value]="armazem.id">
                  {{ armazem.codigo }} - {{ armazem.nome }}{{ armazem.ativo ? '' : ' (inativo)' }}
                </mat-option>
              }
            </mat-select>
            @if (form.controls.armazemId.touched && form.controls.armazemId.hasError('required')) {
              <mat-error>Armazém é obrigatório</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Capacidade (opcional)</mat-label>
            <input matInput type="number" formControlName="capacidade" min="1" />
          </mat-form-field>

          <mat-checkbox formControlName="ativo" class="span-2">Ativa</mat-checkbox>
        </div>
      </mat-dialog-content>

      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Cancelar</button>
        <button mat-flat-button type="submit" [disabled]="salvando()">Salvar</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class LocalizacaoDialog {
  private readonly service = inject(LocalizacaoService);
  private readonly armazemService = inject(ArmazemService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialogRef = inject(MatDialogRef<LocalizacaoDialog>);
  private readonly fb = inject(FormBuilder);

  protected readonly data = inject<LocalizacaoDialogData>(MAT_DIALOG_DATA);
  protected readonly salvando = signal(false);
  protected readonly armazens = signal<Armazem[]>([]);

  protected readonly form = this.fb.group({
    codigo: [
      this.data.localizacao?.codigo ?? '',
      [Validators.required, Validators.pattern(/^[A-Za-z0-9]+-\d{2}-\d{2}$/)],
    ],
    armazemId: [this.data.localizacao?.armazemId ?? null, Validators.required],
    capacidade: [this.data.localizacao?.capacidade ?? null],
    ativo: [this.data.localizacao?.ativo ?? true],
  });

  constructor() {
    this.armazemService.listar(0, 100).subscribe({
      next: (page) => this.armazens.set(page.content),
      error: (error: unknown) => this.erro(error),
    });
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { codigo, armazemId, capacidade, ativo } = this.form.getRawValue();
    if (!codigo || !armazemId) {
      return;
    }

    this.salvando.set(true);
    const payload = { codigo, armazemId, capacidade, ativo: ativo ?? true };
    const localizacao = this.data.localizacao;
    const request$ = localizacao
      ? this.service.atualizar(localizacao.id, payload)
      : this.service.criar(payload);

    request$.subscribe({
      next: () => {
        this.snackBar.open(localizacao ? 'Localização atualizada' : 'Localização criada', 'Fechar', {
          duration: 3000,
        });
        this.dialogRef.close(true);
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
