export type Perfil = 'ADMIN' | 'OPERADOR';

export interface Sessao {
  token: string;
  nome: string;
  perfil: Perfil;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  expiresIn: number;
  nome: string;
  perfil: Perfil;
}
