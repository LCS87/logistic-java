# Logistic MVP

Sistema básico de logística: **Recebimento → Armazenagem → Estoque → Pedido de saída → Separação → Expedição**.

- Backend: Java 21 + Spring Boot 4.2 + Spring Security (JWT)
- Frontend: Angular 22 (standalone components, Vitest como runner de testes)
- Banco: PostgreSQL 17 em Docker

## Status

- [x] **Fase 0** — Setup (backend, frontend, banco, CORS e README)
- [x] **Fase 1** — Cadastros (produto, parceiro, armazém e localização)
- [x] **Fase 2** — Recebimento (conferência, conclusão, estoque na doca e movimentação)
- [x] **Fase 3** — Armazenagem (saldo da doca para a localização definitiva)
- [x] **Fase 4** — Estoque e consulta (saldos, extrato de movimentações e filtros)
- [x] **Fase 5** — Expedição (pedido de saída, separação com baixa e despacho)
- [x] **Fase 6** — Acabamento (dashboard, inventário, JWT com perfis, deploy Docker e testes)

## Qualidade

- **Backend**: 25 testes de integração (JUnit 5 + Testcontainers com PostgreSQL real).
- **Frontend**: testes com Vitest e build de produção.
- **Validação manual**: fluxos de cadastro, recebimento, armazenagem, estoque, expedição, inventário, login e stack Docker completa testados em navegador.

## Escopo (MVP)

| Módulo | O que faz |
| --- | --- |
| Cadastros | Produtos (SKU), fornecedores, clientes, armazéns e localizações (rua/prédio/nível) |
| Recebimento (entrada) | Registra a chegada, confere quantidades e lotes e fecha a entrada |
| Armazenagem | Endereça os itens recebidos em uma localização do armazém |
| Estoque | Saldo por produto e localização + histórico de movimentações |
| Expedição (saída) | Pedido de saída, separação (picking), conferência e despacho |
| Inventário | Ajuste manual de saldo com justificativa |
| Dashboard | Estoque total, entradas e saídas do dia, pedidos pendentes |

Fora do MVP: roteirização, integração com transportadora, nota fiscal, coletor/código de barras, multi-empresa.

## Estrutura

```
logistic-java/
├── backend/                  Spring Boot 4 + Java 21
│   ├── src/main/java/com/logistic/
│   │   ├── auth/ security/ usuario/     login JWT e perfis
│   │   ├── produto/ parceiro/ armazem/ localizacao/
│   │   ├── recebimento/ armazenagem/ estoque/ movimentacao/
│   │   ├── pedido/ inventario/ dashboard/
│   │   └── shared/ config/
│   ├── src/main/resources/db/migration/  migrations Flyway (V1..V6)
│   └── Dockerfile
├── frontend/                 Angular 22 + Material
│   ├── src/app/core/         auth, serviços e modelos compartilhados
│   ├── src/app/features/      uma pasta por módulo (telas e diálogos)
│   ├── src/app/layout/        shell autenticado
│   ├── src/app/shared/        componentes reutilizáveis
│   └── Dockerfile / nginx.conf
├── docs/screenshots/         capturas de tela
├── docker-compose.yml        Postgres (perfil full: backend + frontend)
└── README.md
```

## Pré-requisitos

- Java 21
- Docker + Docker Compose
- Node.js 22+ e npm

O Maven não precisa estar instalado: use o wrapper (`mvnw` / `mvnw.cmd`).

## Como rodar

### 1. Banco de dados

```powershell
docker compose up -d db
```

O PostgreSQL fica em `localhost:5432`, banco `logistic`, usuário `logistic`, senha `logistic`.
Para conferir a saúde: `docker compose ps`.

### 2. Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

- API: http://localhost:8080
- Health: http://localhost:8080/actuator/health

As migrations do Flyway rodam automaticamente na inicialização (`src/main/resources/db/migration`).

### 3. Frontend

```powershell
cd frontend
npm start
```

Acesse http://localhost:4200 e faça login. No primeiro start o backend cria o admin padrão: **admin@logistic.local / admin123** (configurável por `ADMIN_EMAIL`/`ADMIN_PASSWORD`). O menu lateral traz **Dashboard**, **Recebimentos**, **Armazenagem**, **Estoque**, **Inventário**, **Expedição** e, para o perfil ADMIN, **Produtos**, **Parceiros**, **Armazéns** e **Localizações**. Em Recebimentos é possível criar uma entrada, conferir item a item, concluir (lançando o saldo na doca) e acompanhar o saldo da doca na tela de detalhe. Em Armazenagem o saldo é transferido para a localização definitiva, com registro no livro-razão. Em Estoque há o saldo por produto/localização e o extrato completo de movimentações, ambos com filtros e paginação. Em Inventário o saldo é ajustado por contagem com justificativa. Em Expedição o pedido de saída é separado (com baixa de estoque) e despachado com transportadora/placa. O Dashboard resume saldo, entradas/saídas do dia e pendências.

### 4. Testes

```powershell
# backend (usa Testcontainers: o Docker precisa estar em execução)
cd backend
.\mvnw.cmd test

# frontend
cd frontend
npm test -- --watch=false
```

## Exemplos de requisição

```bash
# Login (retorna o token)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@logistic.local","senha":"admin123"}'

# Exceto o login e /actuator/health, todas as chamadas exigem:
#   -H "Authorization: Bearer <token>"

# Ping (backend + banco)
curl http://localhost:8080/api/ping -H "Authorization: Bearer <token>"
# {"status":"ok","database":"up","timestamp":"..."}

# Health do Actuator (público)
curl http://localhost:8080/actuator/health

# Produto
curl -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{"sku":"SKU-001","nome":"Parafuso","unidade":"UN"}'

curl "http://localhost:8080/api/produtos?page=0&size=10&sort=nome"

# Parceiro
curl -X POST http://localhost:8080/api/parceiros \
  -H "Content-Type: application/json" \
  -d '{"tipo":"FORNECEDOR","nome":"ACME","documento":"12.345.678/0001-90"}'

# Armazém
curl -X POST http://localhost:8080/api/armazens \
  -H "Content-Type: application/json" \
  -d '{"codigo":"ARM-01","nome":"Armazém Central"}'

# Localização (armazemId = 1)
curl -X POST http://localhost:8080/api/localizacoes \
  -H "Content-Type: application/json" \
  -d '{"codigo":"A-01-02","armazemId":1,"capacidade":100}'

curl "http://localhost:8080/api/localizacoes?armazemId=1"

# Inativar um produto (soft delete)
curl -X DELETE http://localhost:8080/api/produtos/1

# Recebimento: criar com itens (fornecedorId, armazemId e docaId precisam existir)
curl -X POST http://localhost:8080/api/recebimentos \
  -H "Content-Type: application/json" \
  -d '{"fornecedorId":1,"armazemId":1,"docaId":1,"itens":[{"produtoId":1,"lote":"L-1","quantidadeEsperada":5}]}'

# Conferir o item 1 do recebimento 1
curl -X POST http://localhost:8080/api/recebimentos/1/itens/1/conferir \
  -H "Content-Type: application/json" \
  -d '{"quantidadeConferida":5}'

# Concluir: gera saldo na doca + movimentação de ENTRADA
curl -X POST http://localhost:8080/api/recebimentos/1/concluir

# Saldo por localização (doca) e produto
curl "http://localhost:8080/api/estoque?localizacaoId=1&produtoId=1"

# Armazenagem: mover 4 unidades da doca (origem 1) para a prateleira (destino 2)
curl -X POST http://localhost:8080/api/armazenagem \
  -H "Content-Type: application/json" \
  -d '{"produtoId":1,"origemId":1,"destinoId":2,"lote":"L-1","quantidade":4}'

# Extrato de movimentações (filtros opcionais: produtoId, tipo, localizacaoId, inicio, fim)
curl "http://localhost:8080/api/movimentacoes?produtoId=1&page=0&size=20"
curl "http://localhost:8080/api/movimentacoes?tipo=ARMAZENAGEM"

# Pedido de saída (cliente do tipo CLIENTE)
curl -X POST http://localhost:8080/api/pedidos-saida \
  -H "Content-Type: application/json" \
  -d '{"clienteId":2,"itens":[{"produtoId":1,"quantidadeSolicitada":8}]}'

# Separar (baixa o estoque) e expedir
curl -X POST http://localhost:8080/api/pedidos-saida/1/separar
curl -X POST http://localhost:8080/api/pedidos-saida/1/expedir \
  -H "Content-Type: application/json" \
  -d '{"transportadora":"Transportadora X","placa":"ABC1D23"}'

# Dashboard
curl http://localhost:8080/api/dashboard -H "Authorization: Bearer <token>"

# Inventário: ajuste de saldo com justificativa
curl -X POST http://localhost:8080/api/inventario/ajustes \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"produtoId":1,"localizacaoId":1,"lote":"L-1","quantidadeContada":7,"justificativa":"Contagem cíclica"}'
```

## Configuração

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/logistic` | URL do banco |
| `DB_USER` | `logistic` | Usuário do banco |
| `DB_PASSWORD` | `logistic` | Senha do banco |
| `SERVER_PORT` | `8080` | Porta do backend |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200,http://127.0.0.1:4200` | Origens liberadas (separadas por vírgula) |
| `JWT_SECRET` | valor de desenvolvimento | Chave HMAC do JWT (mín. 32 bytes; troque em produção) |
| `JWT_EXPIRATION` | `PT2H` | Validade do token |
| `ADMIN_EMAIL` | `admin@logistic.local` | E-mail do admin criado no primeiro start |
| `ADMIN_PASSWORD` | `admin123` | Senha inicial do admin (troque em produção) |

A URL do backend no frontend fica em `frontend/src/environments/environment.ts` (dev) e `environment.prod.ts` (`/api`, usado na imagem Docker com proxy do nginx).

## Solução de problemas

### Porta em uso

Se `8080` ou `4200` já estiverem ocupadas por outro projeto:

```powershell
# backend na 8082, liberando o frontend na 4300
$env:SERVER_PORT='8082'
$env:CORS_ALLOWED_ORIGINS='http://localhost:4300'
cd backend; .\mvnw.cmd spring-boot:run

# em outro terminal
cd frontend
npm start -- --port 4300
```

Nesse caso ajuste `apiBaseUrl` em `frontend/src/environments/environment.ts` para `http://localhost:8082/api`.

### Docker

Os testes de integração e o banco exigem o Docker Desktop em execução (`docker info` deve responder).

## Modelo de dados (resumo)

- `produto` (sku, nome, unidade, ativo)
- `parceiro` (tipo: FORNECEDOR ou CLIENTE, nome, documento)
- `armazem`, `localizacao` (código `A-01-02`, armazém, capacidade opcional)
- `recebimento`, `recebimento_item` (fornecedor, status, produto, qtd esperada, qtd conferida, lote)
- `estoque` (produto, localização, lote, quantidade)
- `movimentacao` (tipo: ENTRADA, ARMAZENAGEM, SAIDA, AJUSTE; produto, origem, destino, qtd, data, usuário)
- `pedido_saida`, `pedido_saida_item` (cliente, status, produto, qtd)
- `expedicao` (pedido, transportadora/placa, data de despacho)
- `usuario` (nome, e-mail, senha BCrypt, perfil ADMIN/OPERADOR)

Status:

- Recebimento: `ABERTO → EM_CONFERENCIA → CONCLUIDO` (ou `CANCELADO`)
- Pedido de saída: `CRIADO → EM_SEPARACAO → SEPARADO → EXPEDIDO`

Regras de negócio:

1. O estoque nunca é editado direto. Toda alteração gera uma `movimentacao` (livro-razão).
2. Não é possível separar mais do que o saldo disponível.
3. Só é possível expedir um pedido `SEPARADO`.

## Endpoints

### Cadastros (Fase 1, implementados)

```
GET/POST        /api/produtos          GET/PUT/DELETE /api/produtos/{id}
GET/POST        /api/parceiros         GET/PUT/DELETE /api/parceiros/{id}
GET/POST        /api/armazens          GET/PUT/DELETE /api/armazens/{id}
GET/POST        /api/localizacoes      GET/PUT/DELETE /api/localizacoes/{id}
```

Listagens aceitam `page`, `size` e `sort` (ex.: `?page=0&size=20&sort=nome`). Localizações aceitam também `armazemId`.
O `DELETE` inativa o registro (soft delete); ele não é apagado do banco.

### Operações (Fases 2 a 5, implementadas)

```
GET/POST        /api/recebimentos
GET             /api/recebimentos/{id}
POST            /api/recebimentos/{id}/itens/{itemId}/conferir
POST            /api/recebimentos/{id}/concluir
POST            /api/recebimentos/{id}/cancelar
GET             /api/estoque?produtoId=&localizacaoId=
POST            /api/armazenagem
GET             /api/movimentacoes?produtoId=&tipo=&localizacaoId=&inicio=&fim=
POST            /api/pedidos-saida
GET             /api/pedidos-saida?status=
GET             /api/pedidos-saida/{id}
POST            /api/pedidos-saida/{id}/iniciar-separacao
POST            /api/pedidos-saida/{id}/separar
POST            /api/pedidos-saida/{id}/expedir
```

Status do recebimento: `ABERTO → EM_CONFERENCIA → CONCLUIDO` (ou `CANCELADO`).
A conclusão grava o saldo na doca e uma `movimentacao` de `ENTRADA` por item conferido.
A armazenagem transfere saldo entre localizações e grava uma `movimentacao` de `ARMAZENAGEM`.

Status do pedido: `CRIADO → EM_SEPARACAO → SEPARADO → EXPEDIDO`.
A separação aloca o saldo disponível (ordenado por lote e localização), baixa o estoque e grava uma `movimentacao` de `SAIDA` por alocação. O despacho só é permitido com o pedido `SEPARADO`.

### Autenticação, dashboard e inventário (Fase 6, implementados)

```
POST           /api/auth/login
GET            /api/auth/me
GET            /api/dashboard
POST           /api/inventario/ajustes
```

Perfis: `ADMIN` pode tudo; `OPERADOR` opera o fluxo (recebimento, armazenagem, estoque, expedição, inventário) mas não escreve nos cadastros.
Todas as rotas, exceto `/api/auth/login` e `/actuator/health`, exigem `Authorization: Bearer <token>`.

## Boas práticas adotadas

- DTOs na API, sem expor entidades.
- `@ControllerAdvice` para erros padronizados (a partir da fase 1).
- Operações de estoque em `@Transactional`.
- Migrations com Flyway, sem `ddl-auto=update` (usamos `validate`).
- Autenticação JWT stateless com perfis e senhas BCrypt.
- Commits pequenos por funcionalidade.

## Estratégia de deploy

### Desenvolvimento local

```powershell
docker compose up -d db          # banco
cd backend; .\mvnw.cmd spring-boot:run
cd frontend; npm start
```

### Stack completa em Docker (testada)

```powershell
# 1. Artefatos
cd backend; .\mvnw.cmd -DskipTests package; cd ..
cd frontend; npm ci; npm run build; cd ..

# 2. Imagens + banco + backend + frontend
docker compose --profile full up --build -d

# Frontend (nginx): http://localhost:4200
# Backend:          http://localhost:8080
```

Se as portas padrão estiverem ocupadas:

```powershell
$env:FRONTEND_PORT='4201'
$env:BACKEND_PORT='8083'
docker compose --profile full up --build -d
```

O nginx do frontend serve o build Angular e faz proxy de `/api` para o backend. Para parar: `docker compose --profile full down` (o volume do banco é preservado).

## Checklist antes de merge

- [ ] `mvnw test` verde no backend
- [ ] `npm test -- --watch=false` e `npm run build` verdes no frontend
- [ ] Migrations aplicam do zero (`docker compose down -v` + subir de novo)
- [ ] Fluxo principal testado manualmente no front
- [ ] Sem segredos, senhas ou arquivos `.env` no commit
- [ ] README e ADRs atualizados
- [ ] Commits pequenos e descritivos

## Ordem de prioridade na implementação

1. **Controle de concorrência** (crítico para estoque)
2. **Paginação** (essencial para performance)
3. **Logs estruturados** (facilita debug)
4. **Tratamento de erros robusto** (melhora UX)
5. **Testes de integração** (garante qualidade)
6. **Documentação viva** (README e ADRs sempre atualizados)

## Decisões arquiteturais (ADRs)

### ADR-001: Monorepo com `backend/` e `frontend/`

Contexto: o sistema tem duas aplicações que evoluem juntas.
Decisão: manter as duas no mesmo repositório, com o Compose na raiz.
Consequência: um único clone sobe o ambiente inteiro; CI pode filtrar por pasta.

### ADR-002: Spring Boot 4 em vez de 3

Contexto: o plano original previa Spring Boot 3, mas o Spring Initializr não oferece mais a linha 3.x.
Decisão: usar Spring Boot 4.2 (geração atual) com Java 21.
Consequência: APIs novas de starters (`spring-boot-starter-webmvc`); a documentação oficial deve ser a do Boot 4.

### ADR-003: Estoque como livro-razão

Contexto: saldo pode ser alterado por entrada, armazenagem, saída e ajuste.
Decisão: nenhuma alteração direta em `estoque`; toda mudança gera uma `movimentacao` com origem, destino e quantidade.
Consequência: rastreabilidade total; o saldo pode ser reconstruído a partir do histórico.

### ADR-004: PostgreSQL em Docker e Testcontainers nos testes

Contexto: precisamos do mesmo banco em desenvolvimento e teste.
Decisão: Compose para o dia a dia e Testcontainers nos testes de integração.
Consequência: testes exigem Docker em execução, mas rodam contra o banco real.

### ADR-005: Flyway desde a fase 0

Contexto: o schema vai evoluir em todas as fases.
Decisão: migrations versionadas e `ddl-auto=validate`.
Consequência: o schema é reproduzível; nunca alteramos tabelas pelo Hibernate.

### ADR-006: Vitest no frontend em vez de Karma/Jasmine

Contexto: o Angular 22 usa Vitest como runner padrão; Karma foi descontinuado.
Decisão: seguir o padrão do Angular 22.
Consequência: testes mais rápidos e sem navegador; a sintaxe dos specs continua familiar (describe/it/expect).

### ADR-007: `PageResponse` próprio em vez de serializar `Page`

Contexto: expor `Page` do Spring Data acopla a API ao framework e gera avisos de serialização.
Decisão: converter para um record `PageResponse<T>` (`content`, `page`, `size`, `totalElements`, `totalPages`).
Consequência: contrato estável e explícito, consumido diretamente pelo Angular.

### ADR-008: `DELETE` inativa o registro (soft delete)

Contexto: produtos e localizações são referenciados por movimentações futuras; apagar quebraria o histórico.
Decisão: `DELETE /api/{recurso}/{id}` marca `ativo = false`. O campo `ativo` também pode ser alterado no `PUT`.
Consequência: histórico preservado; as listas mostram o status e o front oferece “Inativar”.

### ADR-009: Angular Material + Reactive Forms

Contexto: precisamos de tabelas, paginação, selects e diálogos consistentes.
Decisão: Angular Material 22 com componentes standalone e formulários reativos tipados (`NonNullableFormBuilder`).
Consequência: UI consistente sem CSS próprio extenso; o tema fica em `angular.json`.

### ADR-010: Estoque materializado + livro-razão

Contexto: o saldo precisa ser consultado rápido, mas toda alteração precisa ser rastreável.
Decisão: manter a tabela `estoque` (saldo por produto/localização/lote) e gravar cada alteração em `movimentacao`.
Consequência: consulta rápida e histórico completo; o saldo pode ser reconstruído a partir das movimentações.

### ADR-011: Concorrência no recebimento

Contexto: duas conclusões simultâneas não podem duplicar saldo.
Decisão: lock pessimista na linha do recebimento e na localização de doca durante a conclusão, além de `@Version` em `estoque` e `recebimento`.
Consequência: conclusões na mesma doca são serializadas; o saldo nunca sofre lost update, ao custo de menos paralelismo na doca.

### ADR-012: Ordem determinística de locks

Contexto: conclusão de recebimento e armazenagem tocam as mesmas linhas de localização/estoque e poderiam se bloquear mutuamente.
Decisão: sempre travar localizações em ordem crescente de id antes de tocar em `estoque`.
Consequência: transações concorrentes adquirem locks na mesma ordem, eliminando deadlocks entre esses fluxos.

### ADR-013: Filtros opcionais com `Specification`

Contexto: parâmetros nulos em HQL (`:param is null`) não têm tipo inferido pelo PostgreSQL e quebram a query.
Decisão: montar o filtro dinamicamente com `Specification` (Criteria), incluindo apenas os predicados informados.
Consequência: SQL enxuto e tipado; o `@EntityGraph` continua evitando N+1 nas listagens.

### ADR-014: Separação automática com baixa de estoque

Contexto: o MVP não tem coletor nem endereçamento manual de picking.
Decisão: na separação, alocar automaticamente os saldos disponíveis (ordem de lote e localização), baixar o estoque e gravar `movimentacao` de `SAIDA` por alocação; se faltar saldo, a transação inteira sofre rollback.
Consequência: uma única transação garante consistência entre pedido e estoque; o despacho apenas registra a expedição.

### ADR-015: JWT stateless com perfis

Contexto: o MVP precisa de login sem servidor de sessão e com dois níveis de acesso.
Decisão: Spring Security com JWT HS256 assinado pelo próprio backend (`JwtEncoder`/`JwtDecoder`), claim `perfil` convertida em `ROLE_ADMIN`/`ROLE_OPERADOR`; senhas com BCrypt.
Consequência: API stateless e testável; o segredo e o admin inicial vêm de variáveis de ambiente e devem ser trocados em produção.

### ADR-016: Deploy com nginx como proxy

Contexto: o frontend Angular precisa consumir a API no mesmo host em produção.
Decisão: imagem do frontend (nginx) serve o build e faz proxy de `/api` para o serviço `backend`; o Compose `full` orquestra banco, backend e frontend.
Consequência: sem CORS em produção e uma única URL de acesso; o build de produção usa `environment.prod.ts` com `apiBaseUrl: '/api'`.


## Capturas de tela

Telas do sistema em funcionamento, com dados de demonstração (stack Docker completa).

### Login

![Tela de login](docs/screenshots/login.png)

### Dashboard

![Dashboard com indicadores](docs/screenshots/dashboard.png)

### Recebimentos

![Lista de recebimentos](docs/screenshots/recebimentos.png)

![Detalhe do recebimento com itens e saldo na doca](docs/screenshots/recebimento-detalhe.png)

### Armazenagem

![Saldos disponíveis para armazenagem](docs/screenshots/armazenagem.png)

### Estoque

![Saldos e extrato de movimentações](docs/screenshots/estoque.png)

### Expedição

![Lista de pedidos de saída](docs/screenshots/expedicao.png)

![Detalhe do pedido expedido](docs/screenshots/expedicao-detalhe.png)

### Inventário

![Ajuste de inventário com justificativa](docs/screenshots/inventario.png)

### Cadastros

![Cadastro de produtos](docs/screenshots/produtos.png)

![Localizações por armazém](docs/screenshots/localizacoes.png)
