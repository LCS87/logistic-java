export interface Produto {
  id: number;
  sku: string;
  nome: string;
  unidade: string;
  ativo: boolean;
}

export interface ProdutoPayload {
  sku: string;
  nome: string;
  unidade: string;
  ativo?: boolean;
}
