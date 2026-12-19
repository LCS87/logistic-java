import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ArmazenagemPayload, ArmazenagemResultado } from './armazenagem.model';

@Injectable({ providedIn: 'root' })
export class ArmazenagemService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/armazenagem`;

  mover(payload: ArmazenagemPayload): Observable<ArmazenagemResultado> {
    return this.http.post<ArmazenagemResultado>(this.baseUrl, payload);
  }
}
