import { RecebimentoStatus } from './recebimento.model';

export const STATUS_LABEL: Record<RecebimentoStatus, string> = {
  ABERTO: 'Aberto',
  EM_CONFERENCIA: 'Em conferência',
  CONCLUIDO: 'Concluído',
  CANCELADO: 'Cancelado',
};

export function classeStatus(status: RecebimentoStatus): string {
  switch (status) {
    case 'CONCLUIDO':
      return 'badge badge-success';
    case 'CANCELADO':
      return 'badge badge-danger';
    case 'EM_CONFERENCIA':
      return 'badge badge-warn';
    default:
      return 'badge badge-info';
  }
}
