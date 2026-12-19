import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/page.model';
import {
  Recebimento,
  RecebimentoPayload,
  RecebimentoResumo,
  RecebimentoStatus,
} from './recebimento.model';

@Injectable({ providedIn: 'root' })
export class RecebimentoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/recebimentos`;

  listar(
    page = 0,
    size = 10,
    status?: RecebimentoStatus | null,
  ): Observable<PageResponse<RecebimentoResumo>> {
    const params: Record<string, string | number> = { page, size, sort: 'id,desc' };
    if (status) {
      params['status'] = status;
    }
    return this.http.get<PageResponse<RecebimentoResumo>>(this.baseUrl, { params });
  }

  buscar(id: number): Observable<Recebimento> {
    return this.http.get<Recebimento>(`${this.baseUrl}/${id}`);
  }

  criar(payload: RecebimentoPayload): Observable<Recebimento> {
    return this.http.post<Recebimento>(this.baseUrl, payload);
  }

  conferir(id: number, itemId: number, quantidadeConferida: number): Observable<Recebimento> {
    return this.http.post<Recebimento>(`${this.baseUrl}/${id}/itens/${itemId}/conferir`, {
      quantidadeConferida,
    });
  }

  concluir(id: number): Observable<Recebimento> {
    return this.http.post<Recebimento>(`${this.baseUrl}/${id}/concluir`, {});
  }

  cancelar(id: number): Observable<Recebimento> {
    return this.http.post<Recebimento>(`${this.baseUrl}/${id}/cancelar`, {});
  }
}
