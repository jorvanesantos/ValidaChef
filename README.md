# ValidaChef

Sistema acadêmico para gestão de insumos, lotes, validade e movimentações de estoque em restaurantes e dark kitchens.

## Tecnologias

- Java 21 e Maven
- Spring Boot, Spring MVC, Spring Data JPA e Spring Security
- MySQL e Thymeleaf
- HTML, CSS e JavaScript puro

## Executar

1. Inicie o MySQL e execute [`validachef/database/01_criacao_banco.sql`](validachef/database/01_criacao_banco.sql).
2. Entre na pasta `validachef`.
3. Execute `mvn test` para validar o projeto.
4. Execute `mvn spring-boot:run` e acesse `http://localhost:8080/`.

Configure `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD` no ambiente ou em `validachef/application-local.properties`. Não versione credenciais.

Consulte [`validachef/README.md`](validachef/README.md) e [`validachef/docs/modelagem-banco.md`](validachef/docs/modelagem-banco.md) para detalhes técnicos.
