# Helpdesk API

![Java 21](https://img.shields.io/badge/Java-21-ED8B00)
![Spring Boot 4.2.1](https://img.shields.io/badge/Spring_Boot-4.2.1-397524)
![Gradle](https://img.shields.io/badge/Gradle-02303A?logo=gradle&logoColor=white)
![JUnit Jupiter](https://img.shields.io/badge/JUnit-Jupiter-225A40)
[![Release v1.0.0](https://img.shields.io/badge/Release-v1.0.0-185ABD)](https://github.com/yMontemor/helpdesk-api/releases/tag/v1.0.0)

API REST para registrar e acompanhar chamados de suporte técnico. Um chamado começa como `ABERTO` e pode ser finalizado uma vez. Uma nova tentativa de finalização retorna `409 Conflict`.

## Índice

1. [Objetivo do projeto](#objetivo-do-projeto)
2. [Tecnologias utilizadas](#tecnologias-utilizadas)
3. [Arquitetura do projeto](#arquitetura-do-projeto)
4. [Funcionalidades](#funcionalidades)
5. [Como executar](#como-executar)
6. [Endpoints](#endpoints)
7. [Exemplos de requisições no Postman](#exemplos-de-requisições-no-postman)
8. [Testes e cobertura](#testes-e-cobertura)
9. [Limitações](#limitações)
10. [Aprendizados](#aprendizados)
11. [Autor](#autor)

## Objetivo do projeto

Desenvolvi a Helpdesk API para consolidar o que aprendi no curso de Java do Jovem Tranquilão. Escolhi o tema a partir da minha experiência com suporte técnico, em que acompanho chamados desde a abertura até a finalização.

Escrevi o código da aplicação manualmente para praticar a criação de uma API em Java, desde o recebimento de uma requisição HTTP até o teste das regras de negócio.

Os exemplos e exercícios das aulas estão no [repositório do curso de Java do Jovem Tranquilão](https://github.com/yMontemor/curso-java-jovem-tranquilao).

## Tecnologias utilizadas

| Tecnologia | Uso no projeto |
| --- | --- |
| Java 21 | Modelagem dos chamados, regras de negócio e armazenamento em memória com `ArrayList`. |
| Spring Boot 4.2.1 e Spring Web MVC | Inicialização da aplicação, injeção de dependências e endpoints HTTP com JSON. |
| Gradle Wrapper | Execução da aplicação, dos testes e da tarefa que gera o JAR. |
| JUnit Jupiter e Spring Boot Test | Testes unitários das regras de negócio e teste de inicialização do contexto Spring. |
| Postman | Verificação manual das requisições e respostas HTTP. |

## Arquitetura do projeto

A Helpdesk API é uma aplicação monolítica organizada em camadas. O Spring Boot executa a API em um único processo. O pacote `controller` cuida da comunicação HTTP, o `business` implementa as regras de negócio e o `model` define os tipos usados por ambos.

```mermaid
flowchart TB
    cliente["Cliente HTTP (Postman)"]
    subgraph api["Helpdesk API · Spring Boot"]
        controller["ChamadoController"]
        business["ChamadoBusiness"]
        dados["ArrayList de chamados em memória"]
        modelo["Model · Chamado e Status"]
        controller -->|Delega operações| business
        business -->|Mantém e consulta| dados
        controller -.->|Recebe e devolve Chamado| modelo
        business -.->|Lê e altera o status| modelo
    end
    cliente -->|Requisição HTTP| controller
    controller -->|Resposta HTTP| cliente
```

As setas contínuas mostram a comunicação e o acesso aos dados. As pontilhadas indicam quais componentes usam o modelo.

| Pacote | Classes | Responsabilidade |
| --- | --- | --- |
| `controller` | [ChamadoController](src/main/java/com/montemor/helpdesk_api/controller/ChamadoController.java) | Recebe as requisições, chama a camada de negócio e define o código HTTP e o corpo da resposta. |
| `business` | [ChamadoBusiness](src/main/java/com/montemor/helpdesk_api/business/ChamadoBusiness.java) | Valida os campos, gera IDs, mantém a lista de chamados e controla a finalização. |
| `model` | [Chamado](src/main/java/com/montemor/helpdesk_api/model/Chamado.java) e [Status](src/main/java/com/montemor/helpdesk_api/model/Status.java) | Representam os dados do chamado e seus estados possíveis, `ABERTO` e `FINALIZADO`. |

### Como a API finaliza um chamado

Ao receber `PATCH /chamados/1/finalizar`, o controller encaminha o ID para a camada de negócio. O resultado da busca e o estado do chamado determinam a resposta.

```mermaid
sequenceDiagram
    participant P as Postman
    participant C as ChamadoController
    participant B as ChamadoBusiness
    P->>C: PATCH /chamados/1/finalizar
    C->>B: finalizar(1)
    B->>B: buscarPorId(1)
    alt ID inexistente
        B-->>C: null
        C-->>P: 404 Not Found
    else Chamado já finalizado
        B-->>C: IllegalStateException
        C-->>P: 409 Conflict
    else Chamado aberto
        B->>B: Altera o status para FINALIZADO
        B-->>C: Chamado atualizado
        C-->>P: 200 OK com o chamado em JSON
    end
```

A separação permite testar a regra de finalização diretamente em `ChamadoBusinessTest`, sem iniciar o servidor HTTP. Por exemplo, o teste `deveImpedirFinalizacaoDuplicada` verifica a exceção que o controller converte em `409 Conflict`.

## Funcionalidades

- Cadastrar um chamado com título, descrição e solicitante obrigatórios. A API gera um ID sequencial e atribui o status `ABERTO`.
- Listar todos os chamados ou consultar um chamado pelo ID.
- Finalizar um chamado aberto e impedir que ele seja finalizado novamente.

## Como executar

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

> **Dados em memória** — Reiniciar a aplicação apaga os chamados e reinicia a sequência de IDs.

Com a aplicação em execução, abra [http://localhost:8080/chamados](http://localhost:8080/chamados). Em uma instância nova, a resposta é `[]`.

## Endpoints

| Método | Rota | Operação | Sucesso | Erros previstos |
| --- | --- | --- | --- | --- |
| POST | `/chamados` | Cadastrar | `201 Created` | `400 Bad Request` |
| GET | `/chamados` | Listar | `200 OK` | — |
| GET | `/chamados/{id}` | Buscar pelo ID | `200 OK` | `404 Not Found` |
| PATCH | `/chamados/{id}/finalizar` | Finalizar | `200 OK` | `404 Not Found`, `409 Conflict` |

## Exemplos de requisições no Postman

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

Para testar a validação, repita o POST com `"titulo": ""` e mantenha os outros campos preenchidos. A resposta esperada é `400 Bad Request`.

**3. Consulte e finalize** usando o ID recebido. As requisições abaixo dispensam corpo. Mantenha a aplicação em execução entre as etapas.

| Requisição | Resultado esperado |
| --- | --- |
| `GET /chamados/1` | `200` com o chamado aberto |
| `PATCH /chamados/1/finalizar` | `200` com o status `FINALIZADO` |
| Repetir o mesmo PATCH | `409` com corpo vazio |
| `GET /chamados/1` | `200` com o status ainda `FINALIZADO` |
| `GET /chamados/99` | `404` se o ID 99 não existir |

## Testes e cobertura

[ChamadoBusinessTest](src/test/java/com/montemor/helpdesk_api/business/ChamadoBusinessTest.java) contém 16 testes unitários. Cada teste começa com uma nova instância da camada de negócio e um chamado preparado por `@BeforeEach`.

| Cenário | Testes |
| --- | ---: |
| Cadastro e geração de IDs | 2 |
| Validação dos campos | 7 |
| Listagem | 1 |
| Busca por ID | 3 |
| Finalização | 3 |
| **Total de testes unitários** | **16** |

Na execução local com cobertura no IntelliJ IDEA, os 16 testes passaram e cobriram 26/26 linhas e 20/20 ramificações de `ChamadoBusiness`. Esses números se referem apenas a essa classe. Os endpoints foram verificados manualmente no Postman.

A suíte completa inclui também [um teste de inicialização do contexto Spring](src/test/java/com/montemor/helpdesk_api/HelpdeskApiApplicationTests.java). Após executar a tarefa `test`, abra `build/reports/tests/test/index.html` para consultar os resultados do Gradle.

## Limitações

A aplicação foi projetada para demonstração local. Não há autenticação, persistência em banco de dados ou controle de concorrência para operações simultâneas.

## Aprendizados

- **Orientação a objetos e Collections.** Modelei o chamado com uma classe e seus estados com um `enum`. Usei um `for-each` para localizar um chamado pelo ID em uma lista e testei a busca pelo segundo elemento.
- **Separação de responsabilidades e injeção de dependências.** O Spring injeta `ChamadoBusiness` em `ChamadoController`. Assim, pude testar as regras de negócio sem iniciar o servidor.
- **Exceções e HTTP.** Diferenciei uma busca sem resultado (`404`) de uma operação incompatível com o estado do chamado (`409`).
- **JUnit e refatoração.** Organizei os testes em preparação, execução e verificação (*Arrange, Act, Assert*). Ao analisar a cobertura, identifiquei uma condição redundante em `finalizar()` e executei os testes novamente depois de removê-la.
- **Git e GitHub.** Registrei funcionalidades, testes e refatorações em commits separados e publiquei a [primeira versão da API](https://github.com/yMontemor/helpdesk-api/releases/tag/v1.0.0).

## Autor

[Gabriel Montemor](https://github.com/yMontemor) · Projeto autoral de estudo de desenvolvimento backend com Java e Spring Boot.
