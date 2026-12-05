# Modelagem do Banco de Dados — ValidaChef

Documentação da modelagem relacional inicial do banco `validachef` (MySQL), projetada para suportar múltiplos restaurantes e *dark kitchens* com isolamento total dos dados, rastreabilidade por lote, controle de validade com prioridade por vencimento (PVPS/FEFO) e histórico auditável de movimentações.

---

## 1. Diagrama Entidade-Relacionamento (ER)

```mermaid
erDiagram
    RESTAURANTE ||--o{ USUARIO : possui
    RESTAURANTE ||--o{ INSUMO : cadastra
    RESTAURANTE ||--o{ MOVIMENTACAO : registra
    INSUMO ||--o{ LOTE : origina
    LOTE ||--o{ MOVIMENTACAO : sofre
    USUARIO ||--o{ MOVIMENTACAO : executa

    RESTAURANTE {
        BIGINT id PK
        VARCHAR nome
        VARCHAR cnpj
        VARCHAR telefone
        VARCHAR email
        BOOLEAN ativo
        DATETIME data_criacao
    }

    USUARIO {
        BIGINT id PK
        BIGINT restaurante_id FK
        VARCHAR nome
        VARCHAR email UK
        VARCHAR senha
        VARCHAR perfil
        BOOLEAN ativo
        DATETIME data_criacao
    }

    INSUMO {
        BIGINT id PK
        BIGINT restaurante_id FK
        VARCHAR nome
        TEXT descricao
        VARCHAR categoria
        VARCHAR unidade_medida
        DECIMAL estoque_minimo
        BOOLEAN ativo
        DATETIME data_criacao
        DATETIME data_atualizacao
    }

    LOTE {
        BIGINT id PK
        BIGINT insumo_id FK
        VARCHAR numero_lote
        DECIMAL quantidade_inicial
        DECIMAL quantidade_disponivel
        DECIMAL custo_unitario
        DATE data_entrada
        DATE data_validade
        VARCHAR fornecedor
        VARCHAR local_armazenamento
        DATETIME data_criacao
    }

    MOVIMENTACAO {
        BIGINT id PK
        BIGINT restaurante_id FK
        BIGINT lote_id FK
        BIGINT usuario_id FK
        VARCHAR tipo
        DECIMAL quantidade
        VARCHAR motivo
        TEXT observacao
        DATETIME data_movimentacao
    }
```

---

## 2. Descrição das Tabelas

### 2.1 `restaurante`
Representa cada restaurante ou *dark kitchen* cadastrado na plataforma. É a entidade raiz que delimita o escopo de isolamento de dados (*multi-tenant*).

| Coluna | Tipo | Nulo | Restrições / Padrão | Descrição |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | Não | `PRIMARY KEY AUTO_INCREMENT` | Identificador único do restaurante |
| `nome` | `VARCHAR(120)` | Não | — | Nome comercial do estabelecimento |
| `cnpj` | `VARCHAR(18)` | Sim | `UNIQUE` (`uk_restaurante_cnpj`) | CNPJ opcional do estabelecimento |
| `telefone` | `VARCHAR(20)` | Sim | — | Telefone de contato |
| `email` | `VARCHAR(160)` | Sim | — | E-mail de contato comercial |
| `ativo` | `BOOLEAN` | Não | `DEFAULT TRUE` | Indica se o estabelecimento está ativo |
| `data_criacao` | `DATETIME` | Não | `DEFAULT CURRENT_TIMESTAMP` | Data e hora de criação do registro |

---

### 2.2 `usuario`
Representa as pessoas que acessam o sistema vinculadas a um restaurante específico.

| Coluna | Tipo | Nulo | Restrições / Padrão | Descrição |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | Não | `PRIMARY KEY AUTO_INCREMENT` | Identificador único do usuário |
| `restaurante_id` | `BIGINT` | Não | `FOREIGN KEY -> restaurante(id)` | Restaurante ao qual o usuário pertence |
| `nome` | `VARCHAR(120)` | Não | — | Nome completo do usuário |
| `email` | `VARCHAR(160)` | Não | `UNIQUE` (`uk_usuario_email`) | E-mail de login único no sistema |
| `senha` | `VARCHAR(255)` | Não | — | Hash **BCrypt** da senha (nunca texto puro) |
| `perfil` | `VARCHAR(20)` | Não | `DEFAULT 'FUNCIONARIO'`, `CHECK ('ADMIN','FUNCIONARIO')` | Nível de acesso do usuário |
| `ativo` | `BOOLEAN` | Não | `DEFAULT TRUE` | Permite inativar acesso sem perder histórico |
| `data_criacao` | `DATETIME` | Não | `DEFAULT CURRENT_TIMESTAMP` | Data e hora de cadastro |

---

### 2.3 `insumo`
Representa o catálogo base de produtos e ingredientes gerenciados por cada restaurante.

| Coluna | Tipo | Nulo | Restrições / Padrão | Descrição |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | Não | `PRIMARY KEY AUTO_INCREMENT` | Identificador único do insumo |
| `restaurante_id` | `BIGINT` | Não | `FOREIGN KEY -> restaurante(id)` | Restaurante proprietário do insumo |
| `nome` | `VARCHAR(120)` | Não | `UNIQUE (restaurante_id, nome)` | Nome do insumo único por restaurante |
| `descricao` | `TEXT` | Sim | — | Detalhes adicionais ou especificações |
| `categoria` | `VARCHAR(60)` | Sim | — | Classificação opcional (ex.: Carnes, Laticínios) |
| `unidade_medida` | `VARCHAR(20)` | Não | — | Unidade obrigatória (ex.: `kg`, `g`, `L`, `mL`, `un`) |
| `estoque_minimo` | `DECIMAL(12,3)` | Não | `DEFAULT 0.000`, `CHECK (>= 0)` | Saldo mínimo para alerta de reposição |
| `ativo` | `BOOLEAN` | Não | `DEFAULT TRUE` | Indica se o insumo está ativo no catálogo |
| `data_criacao` | `DATETIME` | Não | `DEFAULT CURRENT_TIMESTAMP` | Data e hora de criação |
| `data_atualizacao` | `DATETIME` | Não | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Última atualização cadastral |

> **Observação de modelagem:** o saldo total em estoque de um insumo **não** é armazenado diretamente nesta tabela; ele é obtido pela soma de `quantidade_disponivel` dos seus lotes válidos, evitando inconsistências por duplicidade de dado calculado.

---

### 2.4 `lote`
Representa cada entrada ou compra específica de um insumo, mantendo validade, custo e rastreabilidade de origem.

| Coluna | Tipo | Nulo | Restrições / Padrão | Descrição |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | Não | `PRIMARY KEY AUTO_INCREMENT` | Identificador único do lote |
| `insumo_id` | `BIGINT` | Não | `FOREIGN KEY -> insumo(id)` | Insumo ao qual o lote pertence |
| `numero_lote` | `VARCHAR(60)` | Sim | — | Código/identificador do lote do fabricante ou interno |
| `quantidade_inicial` | `DECIMAL(12,3)` | Não | `CHECK (quantidade_inicial > 0)` | Quantidade recebida na entrada |
| `quantidade_disponivel` | `DECIMAL(12,3)` | Não | `CHECK (quantidade_disponivel >= 0)` | Saldo atual restante neste lote |
| `custo_unitario` | `DECIMAL(12,2)` | Não | `DEFAULT 0.00`, `CHECK (custo_unitario >= 0)` | Valor monetário unitário (sem `FLOAT`/`DOUBLE`) |
| `data_entrada` | `DATE` | Não | — | Data do recebimento na cozinha |
| `data_validade` | `DATE` | Não | — | Data de vencimento do lote |
| `fornecedor` | `VARCHAR(120)` | Sim | — | Fornecedor de origem para rastreabilidade |
| `local_armazenamento` | `VARCHAR(100)` | Sim | — | Local físico (ex.: Câmara Fria 01, Estoque Seco) |
| `data_criacao` | `DATETIME` | Não | `DEFAULT CURRENT_TIMESTAMP` | Data e hora do registro no sistema |

---

### 2.5 `movimentacao`
Registra de forma imutável o histórico completo de entradas, saídas, descartes e ajustes de estoque.

| Coluna | Tipo | Nulo | Restrições / Padrão | Descrição |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | Não | `PRIMARY KEY AUTO_INCREMENT` | Identificador único da movimentação |
| `restaurante_id` | `BIGINT` | Não | `FOREIGN KEY -> restaurante(id)` | Restaurante dono da operação (isolamento direto) |
| `lote_id` | `BIGINT` | Não | `FOREIGN KEY -> lote(id)` | Lote movimentado |
| `usuario_id` | `BIGINT` | Sim | `FOREIGN KEY -> usuario(id)` | Usuário responsável quando autenticado |
| `tipo` | `VARCHAR(20)` | Não | `CHECK ('ENTRADA','SAIDA','DESCARTE','AJUSTE')` | Natureza da movimentação |
| `quantidade` | `DECIMAL(12,3)` | Não | `CHECK (quantidade > 0)` | Quantidade movimentada |
| `motivo` | `VARCHAR(255)` | Não | Obrigatório e não vazio em `DESCARTE` | Justificativa da operação |
| `observacao` | `TEXT` | Sim | — | Notas operacionais complementares |
| `data_movimentacao` | `DATETIME` | Não | `DEFAULT CURRENT_TIMESTAMP` | Data e hora exata da movimentação |

---

## 3. Relacionamentos e Integridade

- **`restaurante` 1:N `usuario`**: um restaurante possui vários usuários; cada usuário pertence a um único restaurante (`fk_usuario_restaurante`).
- **`restaurante` 1:N `insumo`**: um restaurante mantém seu próprio catálogo de insumos; cada insumo pertence a um único restaurante (`fk_insumo_restaurante`).
- **`insumo` 1:N `lote`**: um insumo pode ter múltiplos lotes recebidos em datas diferentes com validades e custos distintos; cada lote refere-se a um único insumo (`fk_lote_insumo`).
- **`lote` 1:N `movimentacao`**: cada lote acumula todas as movimentações ocorridas ao longo de seu ciclo de vida (`fk_movimentacao_lote`).
- **`usuario` 1:N `movimentacao`**: registra qual operador realizou cada entrada, saída, descarte ou ajuste (`fk_movimentacao_usuario`).
- **`restaurante` 1:N `movimentacao`**: garante consulta direta e isolada do histórico por estabelecimento (`fk_movimentacao_restaurante`).

### Índices Criados
- `idx_restaurante_ativo` em `restaurante(ativo)`
- `idx_usuario_restaurante` em `usuario(restaurante_id)`
- `idx_insumo_restaurante` em `insumo(restaurante_id)` e `idx_insumo_restaurante_ativo` em `insumo(restaurante_id, ativo)`
- `idx_lote_insumo` em `lote(insumo_id)`, `idx_lote_validade` em `lote(data_validade)` e `idx_lote_pvps` em `lote(insumo_id, data_validade, quantidade_disponivel)`
- `idx_movimentacao_restaurante` em `movimentacao(restaurante_id)`, `idx_movimentacao_lote` em `movimentacao(lote_id)`, `idx_movimentacao_usuario` em `movimentacao(usuario_id)` e `idx_movimentacao_data` em `movimentacao(restaurante_id, data_movimentacao)`

---

## 4. Isolamento por Restaurante e Regras Futuras

1. **Isolamento Multi-Restaurante:** todas as consultas e comandos em `insumo`, `lote` (via `insumo.restaurante_id`) e `movimentacao` (`restaurante_id`) devem filtrar obrigatoriamente pelo `restaurante_id` do usuário autenticado na camada de serviço/repositório. Em `movimentacao`, a aplicação deve validar que `movimentacao.restaurante_id` corresponde exatamente ao restaurante do `lote` e do `usuario`.
2. **Suporte a PVPS/FEFO:** o índice composto `idx_lote_pvps (insumo_id, data_validade, quantidade_disponivel)` permite localizar instantaneamente os lotes com saldo (`quantidade_disponivel > 0`), não vencidos (`data_validade >= CURRENT_DATE`), ordenados pela menor `data_validade` primeiro.
3. **Valor Financeiro em Risco e Estoque Mínimo:** lotes próximos do vencimento ou vencidos têm seu valor em risco obtido diretamente por `quantidade_disponivel * custo_unitario`, e a comparação com `insumo.estoque_minimo` é calculada somando os saldos válidos dos lotes ativos.
4. **Alinhamento com a Etapa 6:** este projeto já conta com classes JPA preliminares em `src/main/java/com/validachef/entity/` com nomenclatura anterior (`restaurantes`, `usuarios`, `insumos`, `lotes`, `movimentacoes_estoque`). Na próxima etapa de evolução das entidades, elas poderão ser alinhadas a este esquema oficial (`01_criacao_banco.sql`).
