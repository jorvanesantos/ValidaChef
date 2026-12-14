# ValidaChef

Sistema acadêmico para restaurantes e dark kitchens controlarem insumos, estoque e prazos de validade. Organiza os produtos em lotes e ajuda a identificar o que precisa ser consumido, reposto ou descartado.

## Funcionalidades

- **Restaurantes e acesso:** cadastro de restaurante e responsável, autenticação e separação dos dados por estabelecimento. O perfil de administrador geral pode selecionar um restaurante ativo para operar.
- **Insumos:** cadastro, edição e controle de estoque mínimo. É possível registrar um lote inicial com quantidade e validade no momento do cadastro.
- **Lotes e validade:** registro de entradas, quantidade, fornecedor, armazenamento e data de validade de cada lote. Um mesmo insumo pode ter lotes com datas diferentes.
- **Painel de validade:** gráfico e filtros para lotes vencidos (vermelho), próximos do vencimento (amarelo) e dentro do prazo (verde), além de alertas de estoque mínimo e movimentações recentes. O prazo de alerta é de cinco dias por padrão.
- **Movimentações:** entradas, saídas, ajustes e descartes com histórico. A saída por validade prioriza os lotes válidos que vencem primeiro; lotes vencidos são bloqueados para consumo.

> A tela de recuperação de senha é apenas demonstrativa e não altera senhas.

## Tecnologias

Java 25, Maven, Spring Boot, Spring MVC, Spring Security, Spring Data JPA, Hibernate, MySQL, Thymeleaf, HTML, CSS e JavaScript.

## Pré-requisitos

- JDK 25.
- MySQL em execução, por exemplo pelo XAMPP.
- Maven no `PATH` para executar os comandos no terminal.
- Para executar pelo VS Code: extensões Java instaladas e projeto importado.

## Preparação e execução

### 1. Criar o banco

Inicie o MySQL e execute o [script de criação](validachef/database/01_criacao_banco.sql) no phpMyAdmin ou no MySQL Workbench. Ele cria o banco `validachef` e as cinco tabelas principais caso ainda não existam.

O script **não apaga dados nem atualiza tabelas existentes**. O Hibernate apenas valida o esquema ao iniciar (`ddl-auto=validate`); se houver incompatibilidade, investigue antes de migrar e faça backup dos dados.

### 2. Configurar a conexão

Os padrões definidos em [application.properties](validachef/src/main/resources/application.properties) são:

| Configuração | Padrão | Variável de ambiente |
|---|---|---|
| Servidor do banco | `localhost` | `DB_HOST` |
| Porta do banco | `3306` | `DB_PORT` |
| Nome do banco | `validachef` | `DB_NAME` |
| Usuário do banco | `root` | `DB_USERNAME` |
| Senha do banco | vazia | `DB_PASSWORD` |

Ajuste esses valores por variáveis de ambiente ou por um arquivo local `validachef/application-local.properties`, ignorado pelo Git. Não envie senhas para o repositório.

### 3. Iniciar a aplicação

**Pelo VS Code:** abra [ValidaChefApplication.java](validachef/src/main/java/com/validachef/ValidaChefApplication.java) e clique em **Run Java** ou em **Run** acima de `main`.

**Pelo terminal**, a partir da raiz do repositório:

```powershell
cd .\validachef
mvn spring-boot:run
```

Após aparecer `Started ValidaChefApplication`, acesse <http://localhost:8080/>. Mantenha o MySQL e a aplicação Java em execução. Para encerrar, use o botão de parar do VS Code ou `Ctrl+C` no terminal.

A porta `8080` é da aplicação; `3306` é do banco. Five Server e Live Server não executam o Spring Boot.

## Primeiros passos

1. Na página inicial, cadastre o restaurante e o responsável; depois faça login.
2. Em **Insumos**, cadastre os produtos e, se desejar, informe o lote inicial.
3. Em **Lotes e Validade**, registre outras entradas, suas quantidades e datas de validade.
4. No **Painel de Validade**, selecione uma situação para filtrar os lotes. Use **Movimentações** para registrar consumo, ajustes ou descarte.

## Testes

Na pasta `validachef`, execute:

```powershell
mvn test
```

Os testes de conexão e de páginas precisam de um banco acessível com o esquema criado. `ConexaoBancoTest` verifica especificamente o banco `validachef`; `PaginasMvcTest` desativa os filtros de segurança e não substitui testes completos de autenticação.

## Estrutura e documentação

- [`validachef/src/main/java`](validachef/src/main/java): controladores, serviços, entidades e repositórios.
- [`validachef/src/main/resources`](validachef/src/main/resources): configurações, páginas Thymeleaf e arquivos estáticos.
- [`validachef/src/test`](validachef/src/test): testes automatizados.
- [`validachef/database`](validachef/database): script de criação do banco.
- [Modelagem do banco](validachef/docs/modelagem-banco.md) e [instruções do projeto Maven](validachef/README.md).

Se o navegador mostrar `ERR_CONNECTION_REFUSED`, confirme que a aplicação está rodando e procure erros no terminal ou no Console de Depuração do VS Code.
