# Documentação técnica do ValidaChef

> Este documento descreve o código existente no workspace. Foi criado apenas para consulta local e **não deve ser enviado ao Git**. O frontend React e o backend Spring Boot são duas implementações separadas: atualmente, o React não chama o backend nem persiste dados no MySQL.

## 1. Resumo do sistema

O ValidaChef foi pensado para restaurantes e cozinhas profissionais controlarem:

- cadastro do restaurante e de quem o administra;
- catálogo de insumos, suas categorias, unidades e níveis mínimos;
- lotes recebidos, fornecedor, local de armazenamento e data de validade;
- saldo atual por lote;
- consumo automático seguindo FEFO (*First Expired, First Out*: usar primeiro o que vence primeiro);
- ajustes e descartes;
- alertas e histórico de movimentações.

O workspace contém duas aplicações:

1. **Frontend React/Vite**, na raiz do repositório, executado em `http://localhost:3000`. É uma interface interativa de demonstração cujo estado fica na memória do navegador.
2. **Backend Spring Boot/Thymeleaf**, em `validachef/`, executado em `http://localhost:8080`. Contém autenticação, regras de negócio, páginas renderizadas no servidor e persistência MySQL.

Essas partes ainda não estão conectadas. A tela do React não usa `fetch`, Axios, uma API HTTP ou `localStorage`; o backend não expõe controladores REST com JSON. Portanto, cadastrar dados na interface React não grava no backend e não cria registros no banco.

## 2. Visão geral e fluxo das camadas

### Frontend React

```text
navegador
  -> index.html
  -> src/main.tsx
  -> src/App.tsx (telas, estado e regras da demonstração)
  -> React atualiza o DOM
```

O Vite compila e serve a aplicação durante o desenvolvimento. Os dados guardados por `useState` duram enquanto a página está aberta; atualizar ou fechar a página os perde.

### Backend Spring Boot

```text
navegador
  -> Spring Security (autenticação e sessão)
  -> Controller (rota, validação do formulário, escolha da tela)
  -> Service (regra de negócio e transação)
  -> Repository (consultas)
  -> Spring Data JPA / Hibernate
  -> MySQL
  -> Thymeleaf renderiza HTML
  -> navegador
```

As páginas do backend são renderizadas no servidor com Thymeleaf. Uma submissão de formulário normalmente segue o padrão **POST/Redirect/GET**: o `Controller` recebe o POST, chama um `Service`, grava a operação e redireciona o navegador para um GET. Mensagens temporárias são transportadas com `RedirectAttributes`.

### Hierarquia de responsabilidades

| Camada/pacote | Responsabilidade | Por que existe |
|---|---|---|
| `config` | Configura segurança, parâmetros e verificação do banco | Mantém decisões de infraestrutura fora das regras de estoque |
| `controller` | Recebe rotas HTTP, valida entrada e escolhe a view | Faz a ligação entre navegador, serviços e templates |
| `dto` | Transporta dados de formulários e resumos | Evita usar a entidade JPA como formulário e permite validar a entrada |
| `service` | Executa regras de domínio, scoping por restaurante e transações | Centraliza regras para que não fiquem duplicadas em cada tela |
| `repository` | Pesquisa e grava entidades | Encapsula acesso ao banco usando Spring Data JPA |
| `entity` | Representa tabelas e relações persistentes | Permite ao Hibernate mapear objetos Java para MySQL |
| `enums` | Define conjuntos fechados de valores do domínio | Evita strings livres e erros de digitação para estados e categorias |
| `templates` | HTML Thymeleaf do backend | Apresenta no navegador os dados que os Controllers colocam no `Model` |
| `static` | CSS, JavaScript e imagens servidos sem renderização | Complementa os templates com apresentação e interações simples |

O fluxo normal de dependências é `Controller -> Service -> Repository`. Os serviços recebem suas dependências por construtor; isso deixa explícito o que cada classe usa e facilita testes com mocks.

## 3. Tecnologias e motivo de uso

### Frontend da raiz

| Tecnologia | Uso no código |
|---|---|
| React 19 | Componentes e renderização declarativa das telas |
| TypeScript 7 | Tipos para páginas, insumos, lotes, movimentações e formulários |
| Vite 8 | Servidor de desenvolvimento rápido e build de produção |
| Tailwind CSS 4 | Estilos utilitários importados em `src/index.css` e integrados pelo plugin do Vite |
| Lucide React | Ícones de menu |
| CSS e fontes externas | Tipografia, cores, responsividade e identidade visual |

`src/main.tsx` cria o ponto de montagem React (`#root`) e renderiza `App`. Não existe biblioteca de roteamento: `App` alterna as telas por meio do estado `pagina`. O `vite.config.ts` também define o alias `@` e copia assets para o diretório `dist` no build.

O `package.json` declara também `@google/genai`, `express`, `dotenv` e `motion`, mas não encontrei uso dessas bibliotecas dentro de `src`. A presença de uma dependência no manifesto, por si só, não significa que ela esteja integrada.

### Backend em `validachef/`

| Tecnologia | Uso no código |
|---|---|
| Java 21 | Linguagem declarada pelo projeto Maven |
| Spring Boot 3.4.3 | Inicialização e configuração automática da aplicação |
| Spring MVC | Rotas HTTP e Controllers tradicionais |
| Thymeleaf | Renderização dos templates HTML no servidor |
| Spring Security | Login com sessão, autorização e logout |
| Spring Data JPA / Hibernate | Mapeamento objeto-relacional e consultas |
| Jakarta Validation | Validação declarativa dos DTOs com `@Valid` |
| MySQL Connector/J | Driver para a conexão com MySQL |
| Maven | Dependências, compilação e testes |
| JUnit 5 e Mockito | Testes de regras e de serviços |

Os *starters* do Spring Boot agrupam dependências com versões compatíveis. O Thymeleaf permite entregar páginas completas sem exigir que a interface JavaScript faça chamadas a uma API para montar cada tela. JPA/Hibernate reduz SQL repetitivo e mapeia relações; MySQL guarda os dados entre reinicializações.

## 4. Estrutura de pastas

```text
src/                         Frontend React + TypeScript
  App.tsx                    Telas e regras da demonstração
  main.tsx                   Inicialização do React
  index.css                  Estilos globais e Tailwind
  assets/images/             Imagens do frontend

validachef/                  Aplicação Java independente
  pom.xml                    Dependências e configuração Maven
  src/main/java/com/validachef/
    ValidaChefApplication.java
    config/                  Segurança, parâmetros, conexão
    controller/              Rotas MVC
    dto/                     Dados de formulários e resumos
    entity/                  Entidades JPA
    enums/                   Valores do domínio
    repository/              Consultas e persistência
    service/                 Regras de negócio
  src/main/resources/
    application.properties   Porta e configuração do MySQL
    templates/               Páginas Thymeleaf
    static/                  CSS, JavaScript e imagens do backend
  src/test/java/             Testes JUnit
```

Há dois conjuntos de recursos visuais: `src/assets` atende ao frontend React; `validachef/src/main/resources/static` atende aos templates do Spring. Ter nomes parecidos não os conecta automaticamente.

## 5. Frontend React: como funciona

### Tipos e estado

Em `src/App.tsx`, os tipos `RestauranteConta`, `Insumo`, `Lote` e `Movimentacao` descrevem os objetos usados pela demonstração. Os tipos `CategoriaInsumo`, `UnidadeMedida`, `StatusValidade`, `TipoMovimentacao` e `Pagina` restringem valores aceitos pelo TypeScript.

`App` mantém com `useState`:

- tela atual, menu e mensagens;
- contas, usuário atual, insumos, lotes e movimentações;
- campos de login e cadastro;
- filtros de catálogo, lotes e histórico;
- campos dos formulários;
- estado do modal de confirmação.

Esses arrays começam vazios. Não há carregamento inicial do Java, chamadas HTTP, persistência local ou sincronização entre abas. A sessão React não é uma sessão segura de autenticação: a conta e a senha ficam apenas em estado JavaScript durante aquela execução. A senha não é hasheada pelo frontend.

### Navegação e componentes auxiliares

- `navegar(destino, limparMensagem)` troca o estado da tela e fecha o menu lateral.
- As condições `pagina === 'home'`, `pagina === 'login'`, `pagina === 'cadastro'` e as condições do painel escolhem o JSX a renderizar.
- `ValidaChefLogo`, `FeedbackBanner`, `PasswordInput` e `AuthShowcase` são componentes de apresentação reutilizados.
- Os botões chamam funções locais; eles não mudam a URL para uma rota HTTP do Spring.

### Cálculos derivados

`useMemo` calcula sem gravar estado duplicado:

- `insumosDoRestaurante`, `lotesDoRestaurante` e `movimentacoesDoRestaurante`: filtra os arrays pelo ID da conta atual;
- `resumoInsumos`: soma os saldos dos lotes ligados ao insumo e compara com o estoque mínimo;
- `lotesDisponiveisFefo`: filtra lotes com saldo, ordena por validade e depois por data de entrada, e calcula status;
- `lotesEmAlerta`, `insumosAbaixoMinimo` e as contagens do painel;
- listas filtradas por busca, categoria, validade ou tipo de movimentação.

Funções utilitárias como `hojeIso`, `formatarDataBr`, `formatarNumero`, `calcularDiasRestantes`, `calcularStatusValidade`, `descricaoStatus` e `descricaoPrazo` formatam e calculam esses dados. A janela de alerta do React é a constante `DIAS_ALERTA = 5`.

### Ações do frontend

| Função | O que faz localmente |
|---|---|
| `realizarCadastro` | Valida campos, senha, confirmação e e-mail repetido; adiciona a conta ao estado e mostra o login |
| `realizarLogin` | Procura a conta e senha no array em memória; muda para o painel se encontrar |
| `sairDaConta` | Limpa a conta atual e volta para o login |
| `abrirNovoInsumo` / `abrirEditarInsumo` | Preparam o formulário de insumo e mudam de tela |
| `salvarInsumo` | Valida e cria/atualiza o insumo no estado |
| `inativarInsumo` | Impede inativação se houver saldo, caso contrário remove o item do array local |
| `abrirNovoLote` / `salvarLote` | Preparam, validam e criam lote; registram também uma entrada no histórico local |
| `descartarLote` | Zera o saldo local e cria movimentação de descarte |
| `executarConsumoFefo` | Distribui consumo entre lotes válidos ordenados por validade e grava saídas locais |
| `executarMovimentacaoManual` | Soma, subtrai ou substitui saldo conforme o tipo e registra histórico local |

Essas funções servem para demonstrar comportamentos de interface. Não substituem os `Service` Java: em particular, uma alteração feita nelas desaparece ao recarregar a página.

## 6. Backend: classes e métodos principais

### Inicialização e configuração

- `ValidaChefApplication.main(args)`: ponto de entrada; chama `SpringApplication.run`.
- `SecurityConfig.passwordEncoder()`: fornece `BCryptPasswordEncoder`, usado para guardar hashes de senha.
- `SecurityConfig.securityFilterChain(http)`: permite acesso público a `/`, `/login`, `/cadastro` e recursos estáticos; exige autenticação nas demais rotas; configura o login em `/login` usando os campos `email` e `senha`; configura logout em `/logout`.
- `ValidaChefProperties`: lê `validachef.estoque.dias-alerta-vencimento` e fornece `getDiasAlertaVencimento` / `setDiasAlertaVencimento`.
- `VerificacaoConexaoMySqlConfig.verificarConexaoBanco(dataSource)`: executa um `CommandLineRunner` na inicialização e tenta abrir uma conexão MySQL. A exceção SQL não é capturada; por isso, banco ou credenciais indisponíveis podem impedir a inicialização completa.
- `GlobalModelAttributes.adicionarUsuarioAtual()`: disponibiliza `usuarioAtual` a todos os templates através de `@ControllerAdvice`.

### Controllers e rotas de tela

Controllers usam `@Controller`, não `@RestController`. Em geral, retornam nomes de templates ou `redirect:/...`, e não JSON.

| Classe | Métodos de ação | Responsabilidade |
|---|---|---|
| `HomeController` | `exibirPaginaInicial(authentication)` | Mostra `home`; se o usuário já está autenticado, redireciona ao painel |
| `AuthController` | `exibirLogin`, `exibirCadastro`, `cadastrarRestaurante` | Mostra login/cadastro; valida confirmação de senha; chama serviço e trata erros |
| `DashboardController` | `exibirDashboard(model)` | Busca resumo de estoque, alertas e seis movimentações recentes e preenche o modelo |
| `InsumoController` | `listar`, `novoFormulario`, `editarFormulario`, `salvar`, `inativar`, `prepararOpcoesFormulario` | Lista e filtra; carrega formulário; delega salvamento e inativação |
| `LoteController` | `listar`, `novoFormulario`, `registrarEntrada`, `descartar` | Lista por validade, prepara entrada, registra lote e encaminha descarte |
| `MovimentacaoController` | `listar`, `registrarConsumoFefo`, `registrarManual`, `carregarDadosPagina` | Prepara abas/histórico e chama os serviços de movimentação |

Nos métodos POST, `@Valid` valida o DTO e `BindingResult` permite devolver o formulário com erros sem executar a operação. `RedirectAttributes` carrega mensagens temporárias no redirecionamento. `Model` fornece listas, opções e dados à view.

### Serviços e regras de negócio

#### Cadastro e identidade

- `CadastroRestauranteService.cadastrar(dto)`: normaliza o e-mail; rejeita e-mail já usado e senhas divergentes; cria o restaurante ativo; codifica a senha com BCrypt; cria o usuário com perfil `ADMIN_RESTAURANTE`; salva os dois objetos dentro de `@Transactional`.
- `UsuarioDetailsService.loadUserByUsername(username)`: busca usuário pelo e-mail e o fornece ao Spring Security.
- `UsuarioAutenticadoService.getUsuarioAtualOpcional()`: consulta o `SecurityContextHolder` e retorna vazio para visitante/anônimo.
- `getUsuarioAtual()`, `getRestauranteAtual()` e `getRestauranteIdAtual()`: convertem a sessão autenticada em usuário/restaurante atual; lançam `RegraNegocioException` se não houver uma sessão válida.
- `RegraNegocioException`: exceção de domínio usada para comunicar erros esperados que os Controllers mostram na página.

#### Insumos

- `InsumoService.listarAtivos()`: lista os insumos ativos do restaurante da sessão.
- `listarResumoEstoque()`: para cada insumo ativo, soma o saldo dos lotes e cria `ResumoEstoqueInsumoDTO`.
- `buscarPorId(id)`: procura pelo ID **e** pelo restaurante atual, evitando carregar insumo de outra cozinha.
- `salvar(dto)`: cria ou atualiza; normaliza nome; verifica duplicidade dentro do restaurante; associa o novo registro ao restaurante da sessão.
- `inativar(id)`: aplica inativação lógica (`ativo=false`), mas só se o saldo total for zero.

#### Lotes e validade

- `LoteService.listarLotesDisponiveisFefo()`: consulta lotes com saldo ordenados por validade/entrada e converte para `LoteValidadeResumoDTO`.
- `listarLotesEmAlertaOuVencidos()`: consulta datas até hoje + janela de alerta.
- `buscarPorId(id)`: limita a busca ao restaurante autenticado.
- `registrarEntrada(dto)`: valida insumo ativo, código repetido e validade não anterior à entrada; cria lote com saldo inicial igual ao atual; grava também uma movimentação `ENTRADA`.
- `normalizarTextoOpcional(valor)`: transforma texto opcional em `null` ou texto sem espaços nas extremidades.
- `Lote.calcularDiasParaVencimento(dataReferencia)` e `calcularStatusValidade(dataReferencia, diasAlerta)`: calculam dias e estado. Saldo zero resulta em `ESGOTADO`; depois são avaliados vencido, vence hoje, próximo (dentro da janela) e dentro do prazo.

#### Movimentações

- `MovimentacaoEstoqueService.listarHistorico()`: obtém o histórico do restaurante atual.
- `registrarMovimentacao(dto)`: busca lote do restaurante; aceita tipos `ENTRADA`, `SAIDA_CONSUMO`, `DESCARTE_VENCIMENTO` e `AJUSTE_INVENTARIO`; bloqueia saída de lote vencido e saldo negativo; salva saldo e evento.
- `registrarConsumoFefo(dto)`: exige quantidade positiva; consulta lotes do insumo pela ordem de validade; remove vencidos; verifica o total disponível antes de alterar qualquer lote; distribui a quantidade necessária do lote mais próximo ao mais distante; grava uma movimentação por lote alterado. O conjunto roda em transação.
- `descartarLoteVencido(loteId, motivo)`: zera o saldo do lote e cria movimentação de descarte integral.
- `validarSaldoSuficiente(lote, quantidade)`: impede retirada acima do saldo.

Em ajuste manual (`AJUSTE_INVENTARIO`), a quantidade recebida é tratada como **novo saldo absoluto**, não como diferença a adicionar. A movimentação guarda o valor informado. Isso é importante ao interpretar o histórico.

### Repositórios

Os repositórios estendem `JpaRepository<Entidade, Long>`. Além de métodos próprios, herdam operações como `save`, `findById` e `delete`.

| Repositório | Consultas próprias |
|---|---|
| `RestauranteRepository` | Nenhuma consulta customizada; usa operações padrão |
| `UsuarioRepository` | `findByEmailIgnoreCase`, `existsByEmailIgnoreCase` |
| `InsumoRepository` | Lista ativa por restaurante ordenada pelo nome; busca por ID/restaurante; busca por nome/restaurante ignorando caixa; verifica duplicado excluindo o ID atual |
| `LoteRepository` | Lotes com saldo ordenados por validade/entrada; lotes por insumo em ordem FEFO; validade até uma data; busca por ID/restaurante; soma estoque; verifica código repetido por insumo |
| `MovimentacaoEstoqueRepository` | Histórico por restaurante com lote e insumo carregados e ordem decrescente de data/hora |

Consultas JPQL em `LoteRepository` filtram pelo restaurante através de `lote.insumo.restaurante.id`; a movimentação não possui coluna direta de restaurante.

### Entidades JPA e tabelas

```mermaid
erDiagram
    RESTAURANTES ||--o{ USUARIOS : restaurante_id
    RESTAURANTES ||--o{ INSUMOS : restaurante_id
    INSUMOS ||--o{ LOTES : insumo_id
    LOTES ||--o{ MOVIMENTACOES_ESTOQUE : lote_id
```

| Entidade / tabela | Dados principais e relações |
|---|---|
| `Restaurante` / `restaurantes` | Nome, tipo, cidade/UF, ativo, timestamps |
| `Usuario` / `usuarios` | Nome, e-mail único, hash da senha, perfil, ativo e `restaurante_id`; implementa `UserDetails` |
| `Insumo` / `insumos` | `restaurante_id`, nome, categoria, unidade, estoque mínimo, observações e ativo; nome + restaurante têm restrição única |
| `Lote` / `lotes` | `insumo_id`, código, fornecedor/local, quantidade inicial/atual, datas, observações e ativo; código + insumo únicos; índice em validade |
| `MovimentacaoEstoque` / `movimentacoes_estoque` | `lote_id`, tipo, quantidade, motivo e data/hora; índice temporal |

As relações do lado do lote e da movimentação são `ManyToOne`; `Insumo` também expõe `OneToMany` lazy para seus lotes. O usuário carrega restaurante com `EAGER`; outras relações principais usam `LAZY`. Chaves são IDs `IDENTITY`. Enumerações são persistidas como texto (`EnumType.STRING`), o que torna o conteúdo legível e evita que mudar a ordem do enum altere o significado armazenado.

Quantidades usam `BigDecimal` e colunas `precision=12, scale=3` para evitar erros de arredondamento típicos de ponto flutuante em medidas de estoque. `@PrePersist` define datas de criação/atualização; `@PreUpdate` atualiza `atualizadoEm`. `equals` compara IDs já atribuídos e `hashCode` usa a classe para permanecer estável antes da persistência.

Não há Flyway/Liquibase no `pom.xml`: o schema é atualizado por `spring.jpa.hibernate.ddl-auto=update`. Isso é prático no desenvolvimento, mas mudanças de produção devem usar migrações controladas; `update` não substitui backup nem cria necessariamente o banco MySQL.

### DTOs e enums

DTOs são objetos de entrada/saída da camada web, não tabelas:

- `CadastroRestauranteDTO`: restaurante, responsável, e-mail, senha e confirmação; usa `@NotBlank`, `@Email`, `@Size` e tipo obrigatório.
- `InsumoFormDTO`: ID opcional para edição, nome, categoria, unidade, mínimo e observações; impede mínimo negativo.
- `LoteFormDTO`: insumo, código, quantidades, datas e campos opcionais; quantidade inicial deve ser maior que zero.
- `MovimentacaoFormDTO`: lote, tipo, quantidade e motivo; quantidade positiva.
- `ConsumoFefoDTO`: insumo, quantidade positiva e motivo.
- `LoteValidadeResumoDTO`: combina entidade `Lote`, dias restantes e status calculado para a interface.
- `ResumoEstoqueInsumoDTO`: combina insumo, saldo e booleano `abaixoDoMinimo`.

Enums: `PerfilUsuario` (`ADMIN_RESTAURANTE`, `OPERADOR_COZINHA`), `TipoEstabelecimento`, `CategoriaInsumo`, `UnidadeMedida`, `StatusValidade` e `TipoMovimentacao`. As descrições legíveis são fornecidas por `getDescricao()` ou, para unidades, `getSigla()` também.

## 7. Rotas MVC que existem hoje

`GET` normalmente abre uma página; `POST` envia um formulário. Os nomes de view abaixo são resolvidos para arquivos em `templates/`.

| Método | Caminho | Ação/view |
|---|---|---|
| GET | `/` | Página pública (`home`) ou redireciona usuário autenticado |
| GET | `/login` | Exibe `auth/login`; mostra mensagem de erro ou logout quando aplicável |
| POST | `/login` | Processado pelo filtro do Spring Security, não por método do `AuthController` |
| GET | `/cadastro` | Exibe `auth/cadastro` |
| POST | `/cadastro` | Valida e cadastra restaurante/administrador; redireciona para login |
| POST | `/logout` | Invalida a sessão e remove o cookie; redireciona para `/login?saiu=true` |
| GET | `/dashboard` | Calcula indicadores e renderiza `dashboard` |
| GET | `/insumos?busca=&categoria=` | Lista/filtra insumos e renderiza `insumos/lista` |
| GET | `/insumos/novo` | Abre `insumos/form` para novo item |
| GET | `/insumos/{id}/editar` | Carrega um insumo pertencente ao restaurante e abre o formulário |
| POST | `/insumos/salvar` | Cria/atualiza o insumo; redireciona para `/insumos` |
| POST | `/insumos/{id}/inativar` | Inativa logicamente; volta para `/insumos` |
| GET | `/lotes?status=` | Lista lotes disponíveis e filtra status |
| GET | `/lotes/novo` | Abre formulário com insumos ativos |
| POST | `/lotes/novo` | Registra entrada inicial de lote |
| POST | `/lotes/{id}/descartar?motivo=&retorno=` | Registra descarte e volta a `/dashboard` ou `/lotes` |
| GET | `/movimentacoes` | Exibe formulários FEFO/manual e histórico |
| POST | `/movimentacoes/consumo-fefo` | Registra consumo distribuído por validade |
| POST | `/movimentacoes/manual` | Registra entrada, saída, descarte ou ajuste em lote |

**Essas rotas não formam uma API REST JSON.** Elas recebem e devolvem HTML, redirecionamentos e formulários. O código atual não declara `@RestController`, rotas `/api/...` ou respostas JSON.

## 8. Fluxos do domínio

### Cadastro e login no backend

1. O navegador obtém `/cadastro` e recebe formulário Thymeleaf.
2. O POST `/cadastro` é validado no `CadastroRestauranteDTO` e no `AuthController` (incluindo igualdade das senhas).
3. `CadastroRestauranteService` confere e-mail, cria restaurante e usuário em uma transação e codifica a senha com BCrypt.
4. O sistema redireciona para `/login`; o cadastro não inicia automaticamente a sessão.
5. O POST `/login` é processado pelo Spring Security. `UsuarioDetailsService` busca pelo e-mail e `Usuario.getPassword()` fornece o hash.
6. Usuário ativo e restaurante ativo podem autenticar. A sessão é então usada pelos serviços para descobrir qual restaurante pode ser acessado.

`Usuario.getAuthorities()` transforma o perfil em `ROLE_<PERFIL>`, e `isEnabled()` exige usuário e restaurante ativos. Apesar disso, a configuração atual só diferencia público de autenticado; ainda não há regras por papel para separar administrador de operador.

### Entrada de um lote

1. `GET /lotes/novo` carrega insumos ativos.
2. O formulário envia `LoteFormDTO` em `POST /lotes/novo`.
3. `LoteService` confirma que o insumo pertence à sessão, está ativo, que o código não se repete e que validade não precede entrada.
4. Salva `Lote` com `quantidadeAtual = quantidadeInicial`.
5. Salva uma movimentação `ENTRADA` para iniciar o histórico.
6. `@Transactional` garante que o lote e a movimentação sejam gravados como uma operação lógica.

### Consumo FEFO

1. O usuário envia insumo e quantidade para `/movimentacoes/consumo-fefo`.
2. O repositório obtém lotes do restaurante/insumo ordenados por `dataValidade` e depois `dataEntrada`.
3. O serviço remove lotes vencidos da lista de candidatos e soma o saldo válido.
4. Se o total for insuficiente, falha sem fazer baixas.
5. Caso suficiente, retira do lote mais próximo, continua para os seguintes e grava uma movimentação por lote utilizado.
6. A transação mantém a atualização dos saldos e o histórico juntos.

### Validade e estoque mínimo

O status considera primeiro se há saldo. Caso haja:

| Condição | Status |
|---|---|
| Validade antes de hoje | `VENCIDO` |
| Validade hoje | `VENCE_HOJE` |
| De 1 até `dias-alerta-vencimento` dias | `PROXIMO_DO_VENCIMENTO` |
| Depois da janela de alerta | `DENTRO_DO_PRAZO` |
| Sem saldo | `ESGOTADO` |

O saldo do insumo é a soma dos saldos de seus lotes ativos. `ResumoEstoqueInsumoDTO` marca como abaixo do mínimo apenas quando o saldo é menor que o mínimo.

## 9. Como criar uma nova rota de tela MVC

Para seguir o padrão já usado:

1. Crie ou escolha um `@Controller`; injete o `Service` necessário pelo construtor.
2. Declare a rota com `@GetMapping`, `@PostMapping` e, se apropriado, um prefixo `@RequestMapping`.
3. Em um GET, carregue dados necessários em `Model` e retorne o nome do template, por exemplo `return "insumos/lista";`.
4. Crie o template em `src/main/resources/templates/...`; use `th:text`, `th:each`, `th:if`, `th:href` e `th:action` para vincular dados e URLs.
5. Para POST, receba um DTO com `@ModelAttribute`, use `@Valid` e coloque `BindingResult` imediatamente após o argumento validado.
6. Chame o `Service`; não coloque SQL ou regras de estoque no Controller.
7. Em sucesso, adicione uma mensagem com `RedirectAttributes` e faça redirect para evitar repetir o POST ao atualizar o navegador.
8. Em erro de validação, recarregue opções no `Model` e retorne o mesmo formulário.
9. Proteja a nova rota: o padrão atual exige usuário autenticado para tudo que não está na lista pública.
10. Escreva testes de serviço para as regras e, se necessário, teste a rota.

Exemplo conceitual de assinatura:

```java
@Controller
@RequestMapping("/fornecedores")
class FornecedorController {
    @GetMapping
    String listar(Model model) {
        // carregar os dados por meio do serviço
        return "fornecedores/lista";
    }
}
```

O trecho é apenas um molde: o projeto ainda não tem entidade, serviço ou template de fornecedor.

## 10. Como adicionar uma API REST JSON

Uma API é útil quando um frontend separado precisa enviar/receber JSON. Ela ainda precisa ser implementada; as rotas MVC atuais não são chamadas automaticamente pelo React.

1. Crie DTOs próprios para request e response. Não devolva diretamente entidades JPA, especialmente `Usuario`, porque elas contêm hash de senha e relações internas.
2. Crie uma classe `@RestController` com prefixo versionado, por exemplo `/api/v1/insumos`.
3. Use `@RequestBody @Valid` para JSON de entrada e retorne `ResponseEntity` com status HTTP apropriado: `201 Created` ao criar, `200 OK` ao consultar/alterar, `204 No Content` ao remover logicamente, `400` para validação, `401/403` para autenticação/autorização, `404` para ausência e `409` para conflito.
4. Delegue a regra ao `InsumoService` ou outro serviço; não acesse repositórios diretamente do Controller REST.
5. Extraia o `restauranteId` da identidade autenticada por `UsuarioAutenticadoService`. Não confie em um `restauranteId` livre enviado pelo cliente, pois isso permitiria tentar acessar dados de outra cozinha.
6. Crie um tratamento padronizado com `@RestControllerAdvice` para transformar erros de validação e `RegraNegocioException` em respostas JSON úteis.
7. Atualize `SecurityConfig` conscientemente. A configuração atual usa sessão e formulário; mantenha CSRF para formulários de navegador. Se uma API usar a mesma sessão, trate CSRF e cookies corretamente; se usar tokens, desenhe autenticação, autorização e expiração explicitamente. Não desative CSRF globalmente como atalho.
8. Para desenvolvimento com Vite em porta 3000 e Spring em 8080, configure um proxy `/api` no Vite ou permita CORS apenas para a origem necessária. Em produção, prefira publicar frontend e API no mesmo domínio/reverse proxy quando possível.
9. No React, troque os `setState` que simulam gravações por chamadas HTTP, trate estados de carregamento/erro e atualize a interface após respostas do servidor.
10. Cubra endpoints com testes de controller e testes de service; confirme autorização entre restaurantes.

Exemplo ilustrativo usando o DTO de formulário atual para simplificar. Em uma API definitiva, prefira DTOs próprios para request e response:

```java
@RestController
@RequestMapping("/api/v1/insumos")
class InsumoApiController {
    private final InsumoService insumoService;

    InsumoApiController(InsumoService insumoService) {
        this.insumoService = insumoService;
    }

    @GetMapping
    ResponseEntity<List<InsumoResponseDTO>> listar() {
        var resposta = insumoService.listarAtivos().stream()
                .map(insumo -> new InsumoResponseDTO(insumo.getId(), insumo.getNome()))
                .toList();
        return ResponseEntity.ok(resposta);
    }

    @PostMapping
    ResponseEntity<InsumoResponseDTO> criar(@Valid @RequestBody InsumoFormDTO request) {
        Insumo salvo = insumoService.salvar(request);
        var resposta = new InsumoResponseDTO(salvo.getId(), salvo.getNome());
        URI location = URI.create("/api/v1/insumos/" + salvo.getId());
        return ResponseEntity.created(location).body(resposta);
    }

    record InsumoResponseDTO(Long id, String nome) {}
}
```

O exemplo mostra o formato, mas precisaria dos imports correspondentes e de ser integrado ao projeto. `@RestController` combina `@Controller` com resposta serializada; `@RequestBody` desserializa JSON; `ResponseEntity` controla status e headers.

## 11. Banco de dados e configuração local

`validachef/src/main/resources/application.properties` usa porta 8080 e configura MySQL:

- host padrão: `localhost`;
- porta: `3306`;
- banco: `validachef`;
- usuário: `root`;
- senha padrão vazia.

Os valores podem ser substituídos por `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD`. O arquivo `application-local.properties` é opcional e ignorado pelo Git, adequado a configurações locais. Não grave senha real em arquivo versionado.

O banco **precisa estar instalado, iniciado e acessível**, e o schema `validachef` deve existir; `ddl-auto=update` atualiza tabelas, não é uma estratégia de provisionamento completo. A configuração atual também habilita `spring.jpa.show-sql=true`, útil no desenvolvimento, mas normalmente desligado em produção para reduzir logs.

Esquema conceitual:

```text
restaurantes (1) --- (N) usuarios
restaurantes (1) --- (N) insumos
insumos      (1) --- (N) lotes
lotes        (1) --- (N) movimentacoes_estoque
```

A movimentação não guarda o usuário que a executou; o histórico registra lote, tipo, quantidade, motivo e horário. Se auditoria de autoria for requisito, será necessário modelar usuário responsável.

## 12. Testes existentes e limites

- `LoteValidadeTest`: testa cálculo de vencido, vence hoje, próximo do vencimento, dentro do prazo e esgotado.
- `MovimentacaoEstoqueServiceTest`: usa Mockito para garantir bloqueio de consumo vencido e consumo FEFO pulando vencidos e distribuindo entre lotes válidos.
- `ConexaoBancoTest`: inicia o contexto Spring e exige conexão MySQL válida com catálogo `validachef`; não é um teste isolado do banco.

Comandos no Windows, executados na raiz:

```powershell
npm.cmd run lint
npm.cmd run build
npm.cmd run dev
mvn -f validachef\pom.xml test
mvn -f validachef\pom.xml spring-boot:run
```

`npm.cmd` evita o bloqueio de scripts do PowerShell que pode afetar `npm.ps1`. O frontend precisa de dependências instaladas; devido ao conflito de peer dependencies entre as faixas atuais de Vite/esbuild, a instalação testada neste workspace precisou de `npm.cmd install --legacy-peer-deps --no-package-lock`. O backend precisa de Maven, JDK compatível e MySQL. Se o banco estiver indisponível, `VerificacaoConexaoMySqlConfig` pode interromper a inicialização.

## 13. Diferenças e pontos importantes para entender o estado atual

1. **Duas implementações:** React em `:3000` e Spring/Thymeleaf em `:8080` não compartilham estado.
2. **Sem API REST:** o backend atual serve HTML. Não existe endpoint `/api/...` nem `@RestController`.
3. **Dados React temporários:** cadastro, login, insumos, lotes e histórico são arrays em memória, não persistem após recarregar.
4. **Senhas da demonstração:** a tela React compara e mantém senha em estado local; não é adequada como autenticação de produção. O backend é que usa BCrypt.
5. **Autorização por restaurante:** os serviços Java obtêm o restaurante pela sessão e filtram as consultas. Essa fronteira deve ser preservada em toda nova rota/API.
6. **Papéis ainda sem política própria:** existe `OPERADOR_COZINHA`, mas a regra web atual exige apenas autenticação, sem restringir operações por role.
7. **Banco obrigatório no arranque atual:** o `CommandLineRunner` testa MySQL sem capturar falhas.
8. **Descarte:** o serviço chamado `descartarLoteVencido` zera saldo e registra evento; a validação de data vencida não é repetida dentro do próprio serviço. A interface e os textos orientam o descarte de vencidos, mas essa regra poderia ser reforçada no backend.
9. **Inativação:** o backend marca insumo como inativo em vez de apagar; a demonstração React remove o registro apenas da memória. São comportamentos diferentes.
10. **Timestamps e histórico:** entidades guardam datas de criação/atualização e movimento, mas o modelo de movimentação não associa autor/usuário.

## 14. Glossário rápido

- **Entidade:** objeto persistente que representa uma tabela/linha.
- **DTO:** objeto usado para entrada/saída da aplicação; não é, por si, uma tabela.
- **Controller:** adaptador entre HTTP, validação, serviço e resposta.
- **Service:** lugar das regras de negócio e limites transacionais.
- **Repository:** interface de acesso a dados; Spring Data gera as operações a partir dos nomes ou JPQL.
- **JPA/Hibernate:** padrão e implementação de ORM que convertem entidades em operações SQL.
- **Thymeleaf:** motor que substitui expressões `th:*` e gera HTML no servidor.
- **FEFO:** baixa primeiro o lote válido com a data de vencimento mais próxima.
- **MVC:** separação entre modelo/dados, controlador e apresentação.
- **REST/JSON:** contrato HTTP para clientes trocarem recursos serializados; não é o padrão de resposta dos Controllers atuais.
- **Transação:** agrupa gravações para que o conjunto seja confirmado ou revertido como uma unidade.
