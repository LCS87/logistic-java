import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/page.model';
import { Localizacao, LocalizacaoPayload } from './localizacao.model';

@Injectable({ providedIn: 'root' })
export class LocalizacaoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/localizacoes`;

  listar(page = 0, size = 10, armazemId?: number | null): Observable<PageResponse<Localizacao>> {
    const params: Record<string, string | number> = { page, size, sort: 'codigo' };
    if (armazemId) {
      params['armazemId'] = armazemId;
    }
    return this.http.get<PageResponse<Localizacao>>(this.baseUrl, { params });
  }

  criar(payload: LocalizacaoPayload): Observable<Localizacao> {
    return this.http.post<Localizacao>(this.baseUrl, payload);
  }

  atualizar(id: number, payload: LocalizacaoPayload): Observable<Localizacao> {
    return this.http.put<Localizacao>(`${this.baseUrl}/${id}`, payload);
  }

  inativar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
