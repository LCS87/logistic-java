import { PedidoStatus } from './pedido-saida.model';

export const PEDIDO_STATUS_LABEL: Record<PedidoStatus, string> = {
  CRIADO: 'Criado',
  EM_SEPARACAO: 'Em separação',
  SEPARADO: 'Separado',
  EXPEDIDO: 'Expedido',
};

export function classePedidoStatus(status: PedidoStatus): string {
  switch (status) {
    case 'EM_SEPARACAO':
      return 'badge badge-warn';
    case 'SEPARADO':
    case 'EXPEDIDO':
      return 'badge badge-success';
    default:
      return 'badge badge-info';
  }
}
