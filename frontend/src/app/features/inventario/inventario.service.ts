import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { InventarioPayload, InventarioResultado } from './inventario.model';

@Injectable({ providedIn: 'root' })
export class InventarioService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/inventario/ajustes`;

  ajustar(payload: InventarioPayload): Observable<InventarioResultado> {
    return this.http.post<InventarioResultado>(this.baseUrl, payload);
  }
}
