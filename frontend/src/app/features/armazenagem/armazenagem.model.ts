export interface ArmazenagemPayload {
  produtoId: number;
  origemId: number;
  destinoId: number;
  lote: string;
  quantidade: number;
}

export interface ArmazenagemResultado {
  movimentacaoId: number;
  produtoSku: string;
  lote: string;
  quantidade: number;
  origemCodigo: string;
  saldoRestanteOrigem: number;
  destinoCodigo: string;
  saldoDestino: number;
}
