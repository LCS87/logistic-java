export interface Armazem {
  id: number;
  codigo: string;
  nome: string;
  ativo: boolean;
}

export interface ArmazemPayload {
  codigo: string;
  nome: string;
  ativo?: boolean;
}
