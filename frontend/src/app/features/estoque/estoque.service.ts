import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/page.model';
import { EstoqueSaldo, Movimentacao, TipoMovimentacao } from './estoque.model';

export interface FiltroMovimentacoes {
  produtoId?: number | null;
  tipo?: TipoMovimentacao | null;
  localizacaoId?: number | null;
  page: number;
  size: number;
}

@Injectable({ providedIn: 'root' })
export class EstoqueService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/estoque`;

  consultar(localizacaoId?: number, page = 0, size = 20, produtoId?: number): Observable<PageResponse<EstoqueSaldo>> {
    const params: Record<string, string | number> = { page, size, sort: 'id' };
    if (localizacaoId) {
      params['localizacaoId'] = localizacaoId;
    }
    if (produtoId) {
      params['produtoId'] = produtoId;
    }
    return this.http.get<PageResponse<EstoqueSaldo>>(this.baseUrl, { params });
  }

  listarMovimentacoes(filtro: FiltroMovimentacoes): Observable<PageResponse<Movimentacao>> {
    const params: Record<string, string | number> = {
      page: filtro.page,
      size: filtro.size,
      sort: 'ocorridaEm,desc',
    };
    if (filtro.produtoId) {
      params['produtoId'] = filtro.produtoId;
    }
    if (filtro.tipo) {
      params['tipo'] = filtro.tipo;
    }
    if (filtro.localizacaoId) {
      params['localizacaoId'] = filtro.localizacaoId;
    }
    return this.http.get<PageResponse<Movimentacao>>(
      `${environment.apiBaseUrl}/movimentacoes`,
      { params },
    );
  }
}
