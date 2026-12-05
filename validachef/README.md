# ValidaChef

Sistema web de gestão de insumos, lotes e controle de validade desenvolvido para restaurantes e *dark kitchens*.

## Objetivo

Auxiliar cozinhas profissionais no controle organizado de matérias-primas, rastreabilidade de lotes e acompanhamento de datas de validade, priorizando o consumo dos itens que vencem primeiro (PVPS/FEFO), evitando desperdícios e mantendo histórico auditável das movimentações.

## Tecnologias

- **Java 21**
- **Spring Boot 3.4.3** (Web/MVC, Spring Security, Spring Data JPA, Validation)
- **Maven**
- **MySQL** (Hibernate / MySQL Connector)
- **Thymeleaf**
- **HTML5, CSS3 e JavaScript puro**

## Arquitetura do Projeto

O código-fonte em `src/main/java/com/validachef/` segue a arquitetura em camadas:

- `config/`: configuração de segurança (`SecurityConfig`), propriedades de estoque (`ValidaChefProperties`) e verificação de conexão MySQL (`VerificacaoConexaoMySqlConfig`).
- `entity/`: entidades JPA mapeadas diretamente para as 5 tabelas do MySQL (`Restaurante`, `Usuario`, `Insumo`, `Lote`, `Movimentacao`).
- `enums/`: domínios de estado e classificação (`CategoriaInsumo`, `PerfilUsuario`, `StatusValidade`, `TipoMovimentacao`, `UnidadeMedida`).
- `repository/`: interfaces `JpaRepository` com consultas JPQL isoladas por `restaurante_id`.
- `service/`: regras de negócio, isolamento multi-restaurante, cálculo de saldo consolidado e movimentações (`CadastroRestauranteService`, `DashboardService`, `InsumoService`, `LoteService`, `MovimentacaoService`, `UsuarioAutenticadoService`, `UsuarioDetailsService`).
- `dto/`: objetos de transferência e formulários validados com Bean Validation.
- `controller/`: rotas MVC (`HomeController`, `AuthController`, `DashboardController`, `InsumoController`, `LoteController`, `MovimentacaoController`).

## Banco de Dados (MySQL / XAMPP)

1. Inicie o serviço **MySQL** no XAMPP.
2. Execute o script `database/01_criacao_banco.sql` no phpMyAdmin ou MySQL Workbench para criar o banco `validachef` e as cinco tabelas (`restaurante`, `usuario`, `insumo`, `lote`, `movimentacao`).
3. A modelagem completa e o diagrama ER estão documentados em `docs/modelagem-banco.md`.
4. As credenciais podem ser ajustadas via variáveis de ambiente (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`) ou arquivo local não versionado `application-local.properties`.

## Execução e Testes

```bash
# Executar testes unitários, de conexão e das páginas MVC
mvn test

# Iniciar a aplicação localmente
mvn spring-boot:run
```

Após iniciar, acesse `http://localhost:8080/`.
