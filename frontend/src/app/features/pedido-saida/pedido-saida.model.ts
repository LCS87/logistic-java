export type PedidoStatus = 'CRIADO' | 'EM_SEPARACAO' | 'SEPARADO' | 'EXPEDIDO';

export interface PedidoResumo {
  id: number;
  clienteNome: string;
  status: PedidoStatus;
  criadoEm: string;
  separadoEm: string | null;
}

export interface PedidoItem {
  id: number;
  produtoId: number;
  produtoSku: string;
  produtoNome: string;
  quantidadeSolicitada: number;
  quantidadeSeparada: number | null;
}

export interface ExpedicaoInfo {
  transportadora: string | null;
  placa: string | null;
  despachadoEm: string;
}

export interface Pedido {
  id: number;
  clienteId: number;
  clienteNome: string;
  status: PedidoStatus;
  criadoEm: string;
  separadoEm: string | null;
  itens: PedidoItem[];
  expedicao: ExpedicaoInfo | null;
}

export interface PedidoPayload {
  clienteId: number;
  itens: { produtoId: number; quantidadeSolicitada: number }[];
}

export interface ExpedicaoPayload {
  transportadora?: string;
  placa?: string;
}
