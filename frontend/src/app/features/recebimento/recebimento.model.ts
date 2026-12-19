export type RecebimentoStatus = 'ABERTO' | 'EM_CONFERENCIA' | 'CONCLUIDO' | 'CANCELADO';

export interface RecebimentoResumo {
  id: number;
  fornecedorNome: string;
  armazemCodigo: string;
  docaCodigo: string;
  status: RecebimentoStatus;
  criadoEm: string;
  concluidoEm: string | null;
}

export interface RecebimentoItem {
  id: number;
  produtoId: number;
  produtoSku: string;
  produtoNome: string;
  lote: string;
  quantidadeEsperada: number;
  quantidadeConferida: number | null;
}

export interface Recebimento {
  id: number;
  fornecedorId: number;
  fornecedorNome: string;
  armazemId: number;
  armazemCodigo: string;
  docaId: number;
  docaCodigo: string;
  status: RecebimentoStatus;
  criadoEm: string;
  concluidoEm: string | null;
  itens: RecebimentoItem[];
}

export interface RecebimentoItemPayload {
  produtoId: number;
  lote?: string;
  quantidadeEsperada: number;
}

export interface RecebimentoPayload {
  fornecedorId: number;
  armazemId: number;
  docaId: number;
  itens: RecebimentoItemPayload[];
}
