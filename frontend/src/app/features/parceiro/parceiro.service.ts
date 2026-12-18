import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/page.model';
import { Parceiro, ParceiroPayload } from './parceiro.model';

@Injectable({ providedIn: 'root' })
export class ParceiroService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/parceiros`;

  listar(page = 0, size = 10, sort = 'nome'): Observable<PageResponse<Parceiro>> {
    return this.http.get<PageResponse<Parceiro>>(this.baseUrl, { params: { page, size, sort } });
  }

  criar(payload: ParceiroPayload): Observable<Parceiro> {
    return this.http.post<Parceiro>(this.baseUrl, payload);
  }

  atualizar(id: number, payload: ParceiroPayload): Observable<Parceiro> {
    return this.http.put<Parceiro>(`${this.baseUrl}/${id}`, payload);
  }

  inativar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
