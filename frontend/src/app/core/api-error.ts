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
  return problem?.detail ?? problem?.title ?? 'Erro inesperado. Tente novamente.';
}
