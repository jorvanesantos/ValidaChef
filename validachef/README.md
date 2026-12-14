# ValidaChef — projeto Maven

Aplicação web de controle de insumos para restaurantes e dark kitchens. Usa Java 25, Maven, Spring Boot, Spring MVC, Spring Security, Spring Data JPA, Hibernate, MySQL, Thymeleaf, HTML, CSS e JavaScript.

## Preparação

1. Instale o **JDK 25**. Para usar comandos `mvn`, instale o Maven e disponibilize-o no `PATH`.
2. Inicie o MySQL e execute [database/01_criacao_banco.sql](database/01_criacao_banco.sql) no phpMyAdmin ou MySQL Workbench. O script cria as cinco tabelas caso não existam; não apaga nem migra tabelas antigas.
3. Configure a conexão se os padrões não corresponderem ao seu ambiente.

As configurações estão em [application.properties](src/main/resources/application.properties). Padrões: servidor web na porta `8080`, banco `validachef` em `localhost:3306` e usuário `root`, com senha vazia. Ajuste por variáveis de ambiente `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD`, ou por `application-local.properties` local e ignorado pelo Git. Nunca envie senhas para o repositório.

O Hibernate usa `spring.jpa.hibernate.ddl-auto=validate`: ele verifica a compatibilidade das tabelas ao iniciar, mas **não cria nem atualiza** o esquema. O script inicial não altera tabelas já existentes; em caso de incompatibilidade, investigue antes de aplicar qualquer migração.

Ao cadastrar um insumo, é possível informar um lote inicial com quantidade, data de entrada e validade. Esse lote gera uma movimentação de entrada; outros lotes, que podem ter datas diferentes, são registrados em **Lotes e Validade**.

O administrador geral acessa a lista de restaurantes e seleciona um estabelecimento para operar. Contas com senha compartilhada são inseguras e devem ser usadas apenas temporariamente em ambiente de demonstração.

## Executar

No VS Code, abra [ValidaChefApplication.java](src/main/java/com/validachef/ValidaChefApplication.java) e clique em **Run** acima de `main`. Ou, com Java 25 e Maven configurados, no terminal desta pasta:

```powershell
mvn spring-boot:run
```

Quando aparecer `Started ValidaChefApplication`, abra <http://localhost:8080/>. O MySQL precisa continuar ativo. Para encerrar, pare a execução no VS Code ou pressione `Ctrl+C` no terminal.

## Testar

```powershell
mvn test
```

Os testes unitários de serviços e validade usam objetos simulados; `ConexaoBancoTest` e `PaginasMvcTest` iniciam o contexto Spring e precisam do banco `validachef` acessível e com as tabelas criadas. `PaginasMvcTest` verifica a renderização das páginas com filtros de segurança desativados; não substitui testes completos de autenticação no navegador.

`src/test` contém esses testes e deve permanecer no projeto. `target` contém resultados gerados pelo Maven e é ignorada pelo Git.

## Onde encontrar mais informações

- [Visão geral, funcionalidades e execução](../README.md)
- [Modelagem das tabelas e relacionamentos](docs/modelagem-banco.md)
