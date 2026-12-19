interface ProblemDetail {
  title?: string;
  detail?: string;
  errors?: Record<string, string>;
}

export function mensagemErro(error: unknown): string {
  const problem = (error as { error?: ProblemDetail })?.error;
  if (problem?.errors) {
    return Object.values(problem.errors).join(' ');
  }
  if (problem?.detail) {
    return problem.detail;
  }

  const status = (error as { status?: number })?.status;
  switch (status) {
    case 0:
      return 'Não foi possível conectar ao servidor.';
    case 401:
      return 'Sessão expirada. Faça login novamente.';
    case 403:
      return 'Você não tem permissão para esta ação.';
    case 404:
      return 'Recurso não encontrado.';
    default:
      return problem?.title ?? 'Erro inesperado. Tente novamente.';
  }
}
