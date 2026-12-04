# mecaniQA API

> API REST para gerenciamento de ordens de serviço, peças e serviços de uma oficina mecânica fictícia (**mecaniQA**).

Desenvolvida como parte da disciplina **Desenvolvimento Web Orientado a Objetos** na **UNEX** — OAT 4.

---

## 📋 Sumário

- [Sobre o Projeto](#-sobre-o-projeto)
- [Tecnologias](#-tecnologias)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Modelo de Dados](#-modelo-de-dados)
- [Endpoints da API](#-endpoints-da-api)
- [Configuração do Banco de Dados](#-configuração-do-banco-de-dados)
- [Como Executar](#-como-executar)
- [Testes](#-testes)
- [Documentação Adicional](#-documentação-adicional)

---

## 🎯 Sobre o Projeto

A **mecaniQA API** é uma aplicação Spring Boot que expõe uma API REST para gerenciar o fluxo de trabalho de uma oficina mecânica. Permite:

- ✅ **Ordens de Serviço**: CRUD completo (criar, listar, buscar, atualizar, excluir)
- ✅ **Peças**: Cadastro e gerenciamento de estoque de peças
- ✅ **Serviços**: Cadastro e gerenciamento de serviços oferecidos
- ✅ **Pedidos/Itens**: Associação de peças e serviços às ordens de serviço com cálculo automático de valor total

### Principais Características

| Característica | Descrição |
|----------------|-----------|
| **Arquitetura** | Spring Boot 4.1.0 (MVC + Data JPA) |
| **Linguagem** | Java 21 |
| **Build** | Gradle (Kotlin DSL) |
| **Banco de Dados** | MySQL 8+ |
| **ORM** | Hibernate / Spring Data JPA |
| **Validação** | Bean Validation + Exceções customizadas |
| **Tratamento de Erros** | `@ControllerAdvice` global |

---

## 🛠 Tecnologias

| Camada | Tecnologia | Versão |
|--------|------------|--------|
| **Framework** | Spring Boot | 4.1.0 |
| **Web** | Spring Web MVC | 4.1.0 |
| **Persistência** | Spring Data JPA | 4.1.0 |
| **Banco** | MySQL Connector/J | 9.x (runtime) |
| **Java** | OpenJDK | 21 |
| **Build** | Gradle | 9.5.1 (wrapper) |
| **Testes** | JUnit 5 + Spring Boot Test | — |

---

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/
│   │   └── br/com/mecaniQA/api/
│   │       ├── ApiApplication.java          # Classe principal
│   │       ├── controller/                  # Controllers REST
│   │       │   ├── GlobalExceptionHandler.java
│   │       │   ├── OrdemServicoController.java
│   │       │   ├── PecaController.java
│   │       │   └── ServicoController.java
│   │       ├── dto/                         # Data Transfer Objects
│   │       │   ├── OrdemServicoRequestDTO.java
│   │       │   └── OrdemServicoResponseDTO.java
│   │       ├── model/                       # Entidades JPA
│   │       │   ├── CategoriaPeca.java
│   │       │   ├── ItemPedido.java
│   │       │   ├── OrdemServico.java
│   │       │   ├── OrdemServicoBuilder.java # Builder pattern
│   │       │   ├── Pedido.java
│   │       │   ├── Peca.java
│   │       │   └── Servico.java
│   │       ├── repository/                  # Spring Data Repositories
│   │       │   ├── ItemPedidoRepository.java
│   │       │   ├── OrdemServicoRepository.java
│   │       │   ├── PedidoRepository.java
│   │       │   ├── PecaRepository.java
│   │       │   └── ServicoRepository.java
│   │       ├── repository/exception/        # Exceções customizadas
│   │       │   ├── DadosInvalidosException.java
│   │       │   ├── OrdemServicoNaoEncontradaException.java
│   │       │   ├── PecaNaoEncontradaException.java
│   │       │   └── ServicoNaoEncontradoException.java
│   │       └── service/                     # Camada de serviço
│   │           ├── OrdemServicoService.java
│   │           ├── PecaService.java
│   │           └── ServicoService.java
│   └── resources/
│       └── application.properties           # Configurações
└── test/
    └── java/br/com/mecaniQA/api/
        └── ApiApplicationTests.java         # Teste de contexto
```

---

## 🗄 Modelo de Dados

### Entidades Principais

```
┌─────────────────┐       ┌──────────────┐       ┌─────────────┐
│  OrdemServico   │◄─────►│    Pedido    │◄─────►│  ItemPedido │
│                 │       │              │       │             │
│ - id            │       │ - id         │       │ - id        │
│ - descricao     │       │ - quantidade │       │ - quantidade│
│ - dataAbertura  │       │ - valorTotal │       │ - valorUnit │
│ - status        │       └──────┬───────┘       └──────┬──────┘
│ - valorTotal    │              │                      │
└────────┬────────┘              │                      │
         │                       ▼                      ▼
         │              ┌──────────────┐       ┌─────────────┐
         │              │    Peca      │       │  Servico    │
         └─────────────►│              │       │             │
                        │ - codigo     │       │ - codigo    │
                        │ - nome       │       │ - nome      │
                        │ - descricao  │       │ - descricao │
                        │ - preco      │       │ - preco     │
                        │ - categoria  │       └─────────────┘
                        │ - estoque    │
                        └──────────────┘
```

### Relacionamentos

| Entidade | Relacionamento | Descrição |
|----------|----------------|-----------|
| `OrdemServico` → `Pedido` | **OneToMany** | Uma OS pode ter vários pedidos |
| `Pedido` → `ItemPedido` | **OneToMany** | Um pedido contém vários itens |
| `ItemPedido` → `Peca` | **ManyToOne** | Item referencia uma peça |
| `ItemPedido` → `Servico` | **ManyToOne** | Item referencia um serviço |
| `Peca` → `CategoriaPeca` | **ManyToOne** | Peça pertence a uma categoria |

---

## 🌐 Endpoints da API

### 📦 Ordens de Serviço (`/ordens`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/ordens` | Criar nova ordem de serviço |
| `GET` | `/ordens` | Listar todas as ordens |
| `GET` | `/ordens/{id}` | Buscar ordem por ID |
| `PUT` | `/ordens/{id}` | Atualizar ordem de serviço |
| `DELETE` | `/ordens/{id}` | Excluir ordem de serviço |

#### Exemplo: Criar Ordem de Serviço

```bash
curl -X POST http://localhost:8080/ordens \
  -H "Content-Type: application/json" \
  -d '{
    "descricaoProblema": "Motor fazendo barulho estranho",
    "status": "ABERTA"
  }'
```

**Response (201 Created):**
```json
{
  "id": 1,
  "descricaoProblema": "Motor fazendo barulho estranho",
  "status": "ABERTA",
  "valorTotal": 0.0
}
```

---

### 🔧 Peças (`/api/pecas`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/api/pecas` | Cadastrar nova peça |
| `GET` | `/api/pecas` | Listar todas as peças |
| `GET` | `/api/pecas/{codigo}` | Buscar peça por código |
| `PUT` | `/api/pecas/{codigo}` | Atualizar peça |
| `DELETE` | `/api/pecas/{codigo}` | Excluir peça |

#### Exemplo: Cadastrar Peça

```bash
curl -X POST http://localhost:8080/api/pecas \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Filtro de Óleo",
    "descricao": "Filtro de óleo original",
    "preco": 45.90,
    "categoria": "FILTROS",
    "estoque": 50
  }'
```

---

### ⚙️ Serviços (`/api/servicos`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/api/servicos` | Cadastrar novo serviço |
| `GET` | `/api/servicos` | Listar todos os serviços |
| `GET` | `/api/servicos/{codigo}` | Buscar serviço por código |
| `PUT` | `/api/servicos/{codigo}` | Atualizar serviço |
| `DELETE` | `/api/servicos/{codigo}` | Excluir serviço |

#### Exemplo: Cadastrar Serviço

```bash
curl -X POST http://localhost:8080/api/servicos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Troca de Óleo",
    "descricao": "Troca completa de óleo e filtro",
    "preco": 120.00
  }'
```

---

## 💾 Configuração do Banco de Dados

O projeto usa **MySQL** como banco de dados relacional. Configurações em `src/main/resources/application.properties`:

```properties
spring.application.name=api

# Conexão MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/mecaniqa?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=@Quest180
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.open-in-view=false
```

### Pré-requisitos

1. **MySQL 8.0+** instalado e rodando
2. Criar o banco de dados:
   ```sql
   CREATE DATABASE mecaniqa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. Ajustar `username` e `password` no `application.properties` conforme seu ambiente

> ⚠️ **Segurança**: Em produção, use variáveis de ambiente para credenciais sensíveis.

---

## 🚀 Como Executar

### Via Gradle Wrapper (Recomendado)

```bash
# Linux/macOS
./gradlew bootRun

# Windows
gradlew.bat bootRun
```

### Via IDE

1. Importe o projeto como **Gradle Project**
2. Execute a classe `ApiApplication.java`
3. A API estará disponível em `http://localhost:8080`

### Build do JAR

```bash
./gradlew build
# JAR gerado em: build/libs/api-0.0.1-SNAPSHOT.jar

# Executar JAR
java -jar build/libs/api-0.0.1-SNAPSHOT.jar
```

---

## 🧪 Testes

```bash
# Executar todos os testes
./gradlew test

# Relatório de testes
# build/reports/tests/test/index.html
```

Atualmente existe um teste de contexto básico (`ApiApplicationTests`) que verifica se a aplicação carrega corretamente.

---

## 📚 Documentação Adicional

| Arquivo | Descrição |
|---------|-----------|
| `MecaniQA API - OAT 1 - Palmas.postman_collection.json` | Collection Postman com exemplos de requisições |
| `apresentacoes/` | Slides das apresentações (OAT 1, 3, 4) |
| `diagrama.png` / `Diagrama_Classes_MecaniQA_OAT1.png` | Diagramas de classes |
| `Diagrama de Atividade .png` | Diagrama de atividades |

---

## 📌 Status do Projeto

✅ **Concluído** — Entrega OAT 4 (Migração para Spring Data JPA)

---

## 👨‍💻 Autor

**FelipehST** — Estudante UNEX  
Disciplina: Desenvolvimento Web Orientado a Objetos

---

## 📄 Licença

Projeto acadêmico sem fins lucrativos.
