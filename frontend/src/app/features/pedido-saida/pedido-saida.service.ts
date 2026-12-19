import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/page.model';
import {
  ExpedicaoPayload,
  Pedido,
  PedidoPayload,
  PedidoResumo,
  PedidoStatus,
} from './pedido-saida.model';

@Injectable({ providedIn: 'root' })
export class PedidoSaidaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/pedidos-saida`;

  listar(page = 0, size = 10, status?: PedidoStatus | null): Observable<PageResponse<PedidoResumo>> {
    const params: Record<string, string | number> = { page, size, sort: 'id,desc' };
    if (status) {
      params['status'] = status;
    }
    return this.http.get<PageResponse<PedidoResumo>>(this.baseUrl, { params });
  }

  buscar(id: number): Observable<Pedido> {
    return this.http.get<Pedido>(`${this.baseUrl}/${id}`);
  }

  criar(payload: PedidoPayload): Observable<Pedido> {
    return this.http.post<Pedido>(this.baseUrl, payload);
  }

  iniciarSeparacao(id: number): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.baseUrl}/${id}/iniciar-separacao`, {});
  }

  separar(id: number): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.baseUrl}/${id}/separar`, {});
  }

  expedir(id: number, payload: ExpedicaoPayload): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.baseUrl}/${id}/expedir`, payload);
  }
}
