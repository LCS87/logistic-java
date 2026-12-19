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
