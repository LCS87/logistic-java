import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/page.model';
import { Produto, ProdutoPayload } from './produto.model';

@Injectable({ providedIn: 'root' })
export class ProdutoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/produtos`;

  listar(page = 0, size = 10, sort = 'nome'): Observable<PageResponse<Produto>> {
    return this.http.get<PageResponse<Produto>>(this.baseUrl, { params: { page, size, sort } });
  }

  criar(payload: ProdutoPayload): Observable<Produto> {
    return this.http.post<Produto>(this.baseUrl, payload);
  }

  atualizar(id: number, payload: ProdutoPayload): Observable<Produto> {
    return this.http.put<Produto>(`${this.baseUrl}/${id}`, payload);
  }

  inativar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
