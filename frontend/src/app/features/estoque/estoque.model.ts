export interface EstoqueSaldo {
  id: number;
  produtoId: number;
  produtoSku: string;
  produtoNome: string;
  localizacaoId: number;
  localizacaoCodigo: string;
  armazemCodigo: string;
  lote: string;
  quantidade: number;
}

export type TipoMovimentacao = 'ENTRADA' | 'ARMAZENAGEM' | 'SAIDA' | 'AJUSTE';

export interface Movimentacao {
  id: number;
  tipo: TipoMovimentacao;
  produtoId: number;
  produtoSku: string;
  produtoNome: string;
  origemId: number | null;
  origemCodigo: string | null;
  destinoId: number | null;
  destinoCodigo: string | null;
  lote: string;
  quantidade: number;
  ocorridaEm: string;
  usuario: string;
  referencia: string | null;
}
