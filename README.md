# Helpdesk API

API REST para registrar e acompanhar chamados de suporte técnico. Um chamado começa como `ABERTO` e pode ser finalizado uma vez. Uma nova tentativa de finalização retorna `409 Conflict`.

**Java 21** · **Spring Boot 4.2.1** · **Spring Web MVC** · **Gradle** · **JUnit Jupiter**

## Objetivo do projeto

Desenvolvi a Helpdesk API para consolidar o que aprendi no curso de Java do Jovem Tranquilão. Escolhi o tema a partir da minha experiência com suporte técnico, em que acompanho chamados desde a abertura até a finalização.

Para praticar com autonomia, escrevi o código da aplicação manualmente. Usei orientação a objetos para representar os chamados, a API de Collections do Java para armazená-los em memória e o Spring Boot para expor as operações pela API REST. Com o JUnit, escrevi testes unitários para verificar regras como a rejeição de uma segunda tentativa de finalizar o mesmo chamado.

Os exemplos e exercícios das aulas estão no [repositório do curso de Java do Jovem Tranquilão](https://github.com/yMontemor/curso-java-jovem-tranquilao).

**Reiniciar a aplicação apaga os chamados e reinicia a sequência de IDs.**

## Executar localmente

Instale o JDK 21 e o Git. O repositório inclui o Gradle Wrapper. A primeira execução precisa de acesso à internet para baixar o Gradle e as dependências.

```sh
git clone https://github.com/yMontemor/helpdesk-api.git
cd helpdesk-api
```

Na raiz do projeto, use o comando correspondente ao seu terminal.

| Tarefa | Windows (PowerShell) | Linux ou macOS |
| --- | --- | --- |
| Iniciar a API | `.\gradlew.bat bootRun` | `sh gradlew bootRun` |
| Executar os testes | `.\gradlew.bat test` | `sh gradlew test` |
| Gerar o JAR | `.\gradlew.bat bootJar` | `sh gradlew bootJar` |

Com a aplicação em execução, abra [http://localhost:8080/chamados](http://localhost:8080/chamados). Em uma instância nova, a resposta é `[]`.

## Endpoints

| Método | Rota | Operação | Sucesso | Erros previstos |
| --- | --- | --- | --- | --- |
| POST | `/chamados` | Cadastrar | `201 Created` | `400 Bad Request` |
| GET | `/chamados` | Listar | `200 OK` | — |
| GET | `/chamados/{id}` | Buscar pelo ID | `200 OK` | `404 Not Found` |
| PATCH | `/chamados/{id}/finalizar` | Finalizar | `200 OK` | `404 Not Found`, `409 Conflict` |

### Exemplo no Postman

**1. Cadastre um chamado** com `POST http://localhost:8080/chamados`. Selecione **Body → raw → JSON** e envie o seguinte conteúdo com `Content-Type: application/json`.

```json
{
  "titulo": "Monitor sem imagem",
  "descricao": "O monitor liga, mas a tela permanece preta.",
  "solicitante": "Gabriel"
}
```

Os três campos são obrigatórios. A API rejeita campos ausentes, nulos, vazios ou preenchidos apenas com espaços. O servidor atribui o ID e o status inicial.

**2. Confira a resposta** `201 Created`. Em uma instância nova, o primeiro cadastro retorna este objeto.

```json
{
  "id": 1,
  "titulo": "Monitor sem imagem",
  "descricao": "O monitor liga, mas a tela permanece preta.",
  "solicitante": "Gabriel",
  "status": "ABERTO"
}
```

**3. Consulte e finalize** usando o ID recebido. As requisições abaixo dispensam corpo. Mantenha a aplicação em execução entre as etapas.

| Requisição | Resultado esperado |
| --- | --- |
| `GET /chamados/1` | `200` com o chamado aberto |
| `PATCH /chamados/1/finalizar` | `200` com o status `FINALIZADO` |
| Repetir o mesmo PATCH | `409` com corpo vazio |
| `GET /chamados/1` | `200` com o status ainda `FINALIZADO` |
| `GET /chamados/99` | `404` se o ID 99 não existir |

## Organização do código

```mermaid
flowchart LR
    A[Cliente HTTP] -->|Requisição| B[ChamadoController]
    B -->|Operação| C[ChamadoBusiness]
    C --> D[(Lista em memória)]
```

- [ChamadoController](src/main/java/com/montemor/helpdesk_api/controller/ChamadoController.java) recebe as requisições e define as respostas HTTP.
- [ChamadoBusiness](src/main/java/com/montemor/helpdesk_api/business/ChamadoBusiness.java) valida os dados, atribui IDs, consulta a lista e controla a finalização.
- [Chamado](src/main/java/com/montemor/helpdesk_api/model/Chamado.java) representa o registro de suporte. [Status](src/main/java/com/montemor/helpdesk_api/model/Status.java) define os estados possíveis.

## Testes e cobertura

[ChamadoBusinessTest](src/test/java/com/montemor/helpdesk_api/business/ChamadoBusinessTest.java) contém 16 testes unitários. Cada teste começa com uma nova instância da camada de negócio e um chamado preparado por `@BeforeEach`.

| Cenário | Testes |
| --- | ---: |
| Cadastro e geração de IDs | 2 |
| Validação dos campos | 7 |
| Listagem | 1 |
| Busca por ID | 3 |
| Finalização | 3 |

Na execução local com cobertura no IntelliJ IDEA, os 16 testes passaram e cobriram 26/26 linhas e 20/20 ramificações de `ChamadoBusiness`. Esses números se referem apenas a essa classe. Os endpoints foram verificados manualmente no Postman.

A suíte completa inclui também [um teste de inicialização do contexto Spring](src/test/java/com/montemor/helpdesk_api/HelpdeskApiApplicationTests.java). Após executar a tarefa `test`, abra `build/reports/tests/test/index.html` para consultar os resultados do Gradle.

## Limites da primeira versão

A aplicação foi projetada para demonstração local. Não há autenticação, persistência em banco de dados ou controle de concorrência para operações simultâneas.
