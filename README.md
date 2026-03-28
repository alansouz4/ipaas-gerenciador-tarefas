#  iPaaS – API de Gerenciamento de Tarefas

Esta é uma API RESTful desenvolvida em **Java 17** com **Spring Boot** para o Desafio Técnico iPaaS. A aplicação permite o gerenciamento de Usuários, Tarefas e Subtarefas de forma relacional, validando regras de negócio e mantendo a consistência dos dados.

## Tecnologias Utilizadas
- **Java 17**
- **Spring Boot 3.2.4** (Web, Data JPA, Validation)
- **PostgreSQL** para produção/docker-compose
- **H2 Database** em memória para desenvolvimento/execução local rápida
- **Lombok** para redução de código boilerplate
- **Springdoc OpenAPI (Swagger)** para documentação da API
- **JUnit 5 & Mockito** para testes unitários
- **Docker e Docker Compose**

## Como Executar o Projeto

O projeto foi configurado com resiliência: se nenhum dado for passado pelo ambiente, ele utilizará naturalmente o baco H2 em memória sem exigir nada extra da sua máquina (além do Java).

### Opção 1: Via Docker (Recomendado)
Para executar com PostgreSQL:
1. Certifique-se de que possui o **Docker** e o **Docker Compose** instalados.
2. Na raiz do projeto, execute:
```bash
docker-compose up --build
```
3. A API estará exposta na porta `8081`.

### Opção 2: Localmente (Com Banco H2)
Apenas com o Java 17 instalado na máquina:
1. Abra o terminal na pasta raiz.
2. No Windows, use o Gradle Wrapper e rode:
```powershell
.\gradlew bootRun
```
*(Para Linux/Mac use `./gradlew bootRun`)*

## Documentação (Swagger)
Ao rodar a aplicação, seja localmente ou via docker, você pode testar os endpoints e ver as assinaturas via Swagger UI acessando:
🔗 **http://localhost:8081/swagger-ui.html**

*No Console do H2 (se local):*
🔗 **http://localhost:8081/h2-console** (URL: `jdbc:h2:mem:tarefasdb`, User: `sa`, Pass: `sa`)

## Principais Endpoints
### Usuários
- `POST /usuarios` → Cadastra um novo usuário
- `GET /usuarios/{id}` → Retorna os detalhes de um usuário

### Tarefas
- `POST /tarefas` → Cria uma nova tarefa (necessita do `usuarioId`)
- `GET /tarefas` → Retorna a lista de tarefas
- `GET /tarefas/usuario/{usuarioId}` → Retorna a lista de tarefas (paginada)
- `PATCH /tarefas/{id}/status` → Altera o status da Tarefa

### Subtarefas
- `POST /tarefas/{tarefaId}/subtarefas` → Cria subtarefa vinculada à Tarefa principal
- `GET /tarefas/{tarefaId}/subtarefas` → Retorna as subtarefas da Tarefa principal
- `PATCH /subtarefas/{id}/status` → Altera o status da Subtarefa

## Rodando os Testes
Para rodar os testes criados:
```bash
.\gradlew test
```
*(Para Linux/Mac use `./gradlew test`)*