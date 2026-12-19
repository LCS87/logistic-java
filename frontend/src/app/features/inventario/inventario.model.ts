export interface InventarioPayload {
  produtoId: number;
  localizacaoId: number;
  lote: string;
  quantidadeContada: number;
  justificativa: string;
}

export interface InventarioResultado {
  produtoSku: string;
  localizacaoCodigo: string;
  lote: string;
  saldoAnterior: number;
  saldoNovo: number;
  diferenca: number;
  movimentacaoId?: number | null;
}
