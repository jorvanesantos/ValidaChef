# ValidaChef — Gestão de Insumos para Restaurantes e Dark Kitchens

Sistema web desenvolvido em **Java 21** com **Spring Boot** e **Thymeleaf** para apoiar restaurantes e dark kitchens no controle de insumos perecíveis, acompanhamento de validade, aplicação de regras **PEPS/PVPS** e redução de desperdícios.

> **Status atual:** Etapa 1 concluída — Estrutura inicial de diretórios, configuração Maven e arquivos base do projeto.

---

## Objetivo do Projeto

O **ValidaChef** centraliza a gestão de estoque de cozinhas profissionais, permitindo futuramente:

- Cadastro de restaurantes e controle de acesso por usuário autenticado;
- Isolamento dos dados por restaurante;
- Cadastro de insumos, lotes e datas de validade;
- Aplicação de regras **PEPS** (Primeiro que Entra, Primeiro que Sai) e **PVPS** (Primeiro que Vence, Primeiro que Sai);
- Registro de consumo, descarte e histórico completo de movimentações;
- Dashboard gerencial com indicadores de estoque e validade.

---

## Tecnologias Utilizadas

### Backend
- **Java 21**
- **Spring Boot** (Spring Web, Spring Data JPA, Spring Security, Bean Validation)
- **Hibernate**
- **Maven**

### Frontend
- **HTML5**, **CSS3** e **JavaScript puro**
- **Thymeleaf**
- **Google Fonts:** Poppins

### Banco de Dados
- **MySQL** (execução local via **XAMPP**)

---

## Estrutura de Pastas

```text
validachef/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/validachef/
    │   │   ├── ValidaChefApplication.java
    │   │   ├── config/       # Configurações (Spring Security, beans, etc.)
    │   │   ├── controller/   # Controladores web (recebem requisições HTTP)
    │   │   ├── entity/       # Entidades JPA mapeadas para tabelas MySQL
    │   │   ├── repository/   # Interfaces Spring Data JPA
    │   │   ├── service/      # Regras de negócio e transações
    │   │   ├── dto/          # Objetos de transferência e validação de formulários
    │   │   └── enums/        # Enumerações (papéis, tipos de movimentação, status)
    │   └── resources/
    │       ├── application.properties
    │       ├── templates/    # Páginas HTML com Thymeleaf
    │       │   └── fragments/
    │       └── static/       # Arquivos estáticos (CSS, JS e imagens)
    │           ├── css/
    │           ├── js/
    │           └── imagens/
    └── test/
        └── java/com/validachef/
```

---

## Como Configurar o MySQL (XAMPP)

1. Abra o painel de controle do **XAMPP** e inicie o serviço **MySQL**.
2. Acesse o **phpMyAdmin** (`http://localhost/phpmyadmin`) ou o terminal MySQL.
3. Crie o banco de dados (ou utilize a criação automática configurada na URL JDBC nas próximas etapas):

```sql
CREATE DATABASE IF NOT EXISTS validachef_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

4. Defina as credenciais por variáveis de ambiente ou em um arquivo `application-local.properties` (ignorado pelo Git) para nunca expor senhas reais no repositório:
   - `DB_URL` (padrão: `jdbc:mysql://localhost:3306/validachef_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Sao_Paulo`)
   - `DB_USERNAME` (padrão: `root`)
   - `DB_PASSWORD` (padrão: vazio no XAMPP local)

---

## Como Executar

### Pré-requisitos
- **JDK 21** instalado
- **Maven** instalado (ou extensão Java/Maven no VS Code)
- **XAMPP** com **MySQL** em execução

### Pelo terminal (a partir da pasta `validachef/`)
```bash
mvn spring-boot:run
```

### Pelo Visual Studio Code
1. Abra a pasta `validachef` no VS Code (`File > Open Folder...`).
2. Instale o pacote recomendado **Extension Pack for Java** e **Spring Boot Extension Pack**.
3. Aguarde o carregamento do projeto Maven e execute a classe `ValidaChefApplication.java`.

---

## Como Acessar a Aplicação

Após a inicialização da aplicação (a partir da Etapa 2), acesse no navegador:

- `http://localhost:8080`
