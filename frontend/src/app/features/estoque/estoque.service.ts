import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/page.model';
import { EstoqueSaldo } from './estoque.model';

@Injectable({ providedIn: 'root' })
export class EstoqueService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/estoque`;

  consultar(localizacaoId?: number, page = 0, size = 20): Observable<PageResponse<EstoqueSaldo>> {
    const params: Record<string, string | number> = { page, size, sort: 'id' };
    if (localizacaoId) {
      params['localizacaoId'] = localizacaoId;
    }
    return this.http.get<PageResponse<EstoqueSaldo>>(this.baseUrl, { params });
  }
}
