# Documentação técnica do ValidaChef

## Visão geral

O ValidaChef é uma aplicação web para gestão de insumos de restaurantes e dark kitchens. O sistema registra lotes, acompanha datas de validade e mantém o histórico de movimentações de estoque. A interface é renderizada pelo Spring MVC com Thymeleaf.

## Tecnologias

- Java 21 e Maven
- Spring Boot 3.4.3, Spring MVC, Spring Security, Spring Data JPA e Hibernate
- MySQL
- Thymeleaf, HTML, CSS e JavaScript puro

## Organização

O projeto executável fica em `validachef/`.

| Pasta | Responsabilidade |
|---|---|
| `src/main/java/com/validachef/entity` | Entidades persistidas com JPA |
| `src/main/java/com/validachef/repository` | Consultas e persistência |
| `src/main/java/com/validachef/service` | Regras de negócio e transações |
| `src/main/java/com/validachef/controller` | Rotas MVC e fluxo entre formulário e serviço |
| `src/main/java/com/validachef/dto` | Dados de formulários e respostas |
| `src/main/java/com/validachef/enums` | Valores fixos do domínio |
| `src/main/java/com/validachef/config` | Segurança e configurações da aplicação |
| `src/main/resources/templates` | Páginas Thymeleaf |
| `src/main/resources/static` | CSS, JavaScript e imagens |
| `database` | Script de criação do schema MySQL |

## Modelo de dados

O schema principal é criado por `database/01_criacao_banco.sql`.

- `restaurante` possui usuários e insumos.
- `usuario` pertence a um restaurante.
- `insumo` pertence a um restaurante e possui lotes.
- `lote` pertence a um insumo e guarda saldo, custo, entrada e validade.
- `movimentacao` registra tipo, quantidade, motivo, data, lote, restaurante e, quando disponível, usuário responsável.

As entidades Java e o script SQL usam as cinco tabelas principais: `restaurante`, `usuario`, `insumo`, `lote` e `movimentacao`.

## Regras de estoque

- O saldo disponível é controlado no lote.
- A entrada de um lote registra também a movimentação inicial.
- Saídas de produção priorizam lotes válidos pela data de vencimento e pela data de entrada (PVPS/FEFO); lotes vencidos não são consumidos como produção.
- O descarte integral exige um motivo e gera uma movimentação, preservando o histórico.
- Consultas de insumos, lotes e movimentações são limitadas ao restaurante do usuário autenticado.
- Senhas de cadastro são armazenadas com BCrypt.

## Acesso e configuração

As páginas `/`, `/login` e `/cadastro` são públicas. Painel, insumos, lotes e movimentações exigem autenticação.

Configure a conexão com MySQL usando `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD`, ou um arquivo local `application-local.properties`, que não deve ser versionado. A aplicação valida o schema na inicialização; crie-o antes de executar a aplicação.

## Executar e testar

Na pasta `validachef/`:

```shell
mvn test
mvn spring-boot:run
```

Os testes de contexto (`ConexaoBancoTest` e `PaginasMvcTest`) precisam que o MySQL configurado e o schema estejam acessíveis. Os testes unitários de serviços usam Mockito e não dependem de uma conexão real.
