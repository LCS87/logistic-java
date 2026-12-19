import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

export interface ExpedirDialogData {
  pedidoId: number;
}

@Component({
  selector: 'app-expedir-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule],
  template: `
    <h2 mat-dialog-title>Expedir pedido #{{ data.pedidoId }}</h2>
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <mat-dialog-content>
        <div class="form-grid">
          <mat-form-field appearance="outline">
            <mat-label>Transportadora</mat-label>
            <input matInput formControlName="transportadora" maxlength="120" />
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Placa</mat-label>
            <input matInput formControlName="placa" maxlength="10" placeholder="ABC1D23" />
          </mat-form-field>
        </div>
      </mat-dialog-content>

      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Cancelar</button>
        <button mat-flat-button type="submit">Confirmar expedição</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class ExpedirDialog {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<ExpedirDialog>);

  protected readonly data = inject<ExpedirDialogData>(MAT_DIALOG_DATA);

  protected readonly form = this.fb.group({
    transportadora: ['', Validators.maxLength(120)],
    placa: ['', Validators.maxLength(10)],
  });

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { transportadora, placa } = this.form.getRawValue();
    this.dialogRef.close({ transportadora: transportadora ?? '', placa: placa ?? '' });
  }
}
