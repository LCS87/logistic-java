export interface Localizacao {
  id: number;
  codigo: string;
  armazemId: number;
  armazemCodigo: string;
  armazemNome: string;
  capacidade: number | null;
  ativo: boolean;
}

export interface LocalizacaoPayload {
  codigo: string;
  armazemId: number;
  capacidade?: number | null;
  ativo?: boolean;
}
