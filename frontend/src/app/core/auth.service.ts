import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, map } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginResponse, Sessao } from './auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly storageKey = 'logistic.sessao';

  private readonly sessao = signal<Sessao | null>(this.lerSessao());

  readonly autenticado = computed(() => this.sessao() !== null);
  readonly nome = computed(() => this.sessao()?.nome ?? '');
  readonly perfil = computed(() => this.sessao()?.perfil ?? null);
  readonly token = computed(() => this.sessao()?.token ?? null);
  readonly isAdmin = computed(() => this.perfil() === 'ADMIN');

  login(email: string, senha: string): Observable<Sessao> {
    return this.http
      .post<LoginResponse>(`${environment.apiBaseUrl}/auth/login`, { email, senha })
      .pipe(
        map((response) => {
          const sessao: Sessao = {
            token: response.token,
            nome: response.nome,
            perfil: response.perfil,
          };
          localStorage.setItem(this.storageKey, JSON.stringify(sessao));
          this.sessao.set(sessao);
          return sessao;
        }),
      );
  }

  logout(): void {
    localStorage.removeItem(this.storageKey);
    this.sessao.set(null);
    this.router.navigate(['/login']);
  }

  private lerSessao(): Sessao | null {
    try {
      const raw = localStorage.getItem(this.storageKey);
      return raw ? (JSON.parse(raw) as Sessao) : null;
    } catch {
      return null;
    }
  }
}
