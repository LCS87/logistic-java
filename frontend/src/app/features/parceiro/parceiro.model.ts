export type TipoParceiro = 'FORNECEDOR' | 'CLIENTE';

export interface Parceiro {
  id: number;
  tipo: TipoParceiro;
  nome: string;
  documento: string | null;
  ativo: boolean;
}

export interface ParceiroPayload {
  tipo: TipoParceiro;
  nome: string;
  documento?: string | null;
  ativo?: boolean;
}
