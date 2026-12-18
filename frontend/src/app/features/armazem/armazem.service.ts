import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/page.model';
import { Armazem, ArmazemPayload } from './armazem.model';

@Injectable({ providedIn: 'root' })
export class ArmazemService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/armazens`;

  listar(page = 0, size = 10, sort = 'nome'): Observable<PageResponse<Armazem>> {
    return this.http.get<PageResponse<Armazem>>(this.baseUrl, { params: { page, size, sort } });
  }

  criar(payload: ArmazemPayload): Observable<Armazem> {
    return this.http.post<Armazem>(this.baseUrl, payload);
  }

  atualizar(id: number, payload: ArmazemPayload): Observable<Armazem> {
    return this.http.put<Armazem>(`${this.baseUrl}/${id}`, payload);
  }

  inativar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
