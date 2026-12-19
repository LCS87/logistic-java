import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { mensagemErro } from '../../core/api-error';
import { EstoqueSaldo } from '../estoque/estoque.model';
import { Localizacao } from '../localizacao/localizacao.model';
import { LocalizacaoService } from '../localizacao/localizacao.service';
import { ArmazenagemService } from './armazenagem.service';

export interface ArmazenagemDialogData {
  saldo: EstoqueSaldo;
}

@Component({
  selector: 'app-armazenagem-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  template: `
    <h2 mat-dialog-title>Mover saldo</h2>
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <mat-dialog-content>
        <div class="detail-grid">
          <div>
            <div class="detail-label">Produto</div>
            <div class="detail-value">{{ data.saldo.produtoSku }} - {{ data.saldo.produtoNome }}</div>
          </div>
          <div>
            <div class="detail-label">Origem</div>
            <div class="detail-value">{{ data.saldo.localizacaoCodigo }}</div>
          </div>
          <div>
            <div class="detail-label">Lote</div>
            <div class="detail-value">{{ data.saldo.lote || '—' }}</div>
          </div>
          <div>
            <div class="detail-label">Disponível</div>
            <div class="detail-value">{{ data.saldo.quantidade }}</div>
          </div>
        </div>

        <div class="form-grid">
          <mat-form-field appearance="outline" class="span-2">
            <mat-label>Localização de destino</mat-label>
            <mat-select formControlName="destinoId">
              @for (localizacao of destinos(); track localizacao.id) {
                <mat-option [value]="localizacao.id">
                  {{ localizacao.armazemCodigo }} · {{ localizacao.codigo }}
                </mat-option>
              }
            </mat-select>
            @if (form.controls.destinoId.touched && form.controls.destinoId.hasError('required')) {
              <mat-error>Destino é obrigatório</mat-error>
            }
          </mat-form-field>

          <mat-form-field appearance="outline" class="span-2">
            <mat-label>Quantidade</mat-label>
            <input matInput type="number" formControlName="quantidade" min="0.001" step="0.001" />
            @if (form.controls.quantidade.hasError('max')) {
              <mat-error>Máximo disponível: {{ data.saldo.quantidade }}</mat-error>
            }
            @if (form.controls.quantidade.hasError('min')) {
              <mat-error>Informe uma quantidade maior que zero</mat-error>
            }
          </mat-form-field>
        </div>
      </mat-dialog-content>

      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Cancelar</button>
        <button mat-flat-button type="submit" [disabled]="salvando()">Mover</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class ArmazenagemDialog {
  private readonly service = inject(ArmazenagemService);
  private readonly localizacaoService = inject(LocalizacaoService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialogRef = inject(MatDialogRef<ArmazenagemDialog>);
  private readonly fb = inject(FormBuilder);

  protected readonly data = inject<ArmazenagemDialogData>(MAT_DIALOG_DATA);
  protected readonly destinos = signal<Localizacao[]>([]);
  protected readonly salvando = signal(false);

  protected readonly form = this.fb.group({
    destinoId: [null as number | null, Validators.required],
    quantidade: [
      this.data.saldo.quantidade,
      [Validators.required, Validators.min(0.001), Validators.max(this.data.saldo.quantidade)],
    ],
  });

  constructor() {
    this.localizacaoService.listar(0, 100).subscribe({
      next: (page) =>
        this.destinos.set(
          page.content.filter(
            (localizacao) => localizacao.ativo && localizacao.id !== this.data.saldo.localizacaoId,
          ),
        ),
      error: (error: unknown) => this.erro(error),
    });
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { destinoId, quantidade } = this.form.getRawValue();
    if (!destinoId || !quantidade) {
      return;
    }

    this.salvando.set(true);
    this.service
      .mover({
        produtoId: this.data.saldo.produtoId,
        origemId: this.data.saldo.localizacaoId,
        destinoId,
        lote: this.data.saldo.lote,
        quantidade,
      })
      .subscribe({
        next: (resultado) => this.dialogRef.close(resultado),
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
