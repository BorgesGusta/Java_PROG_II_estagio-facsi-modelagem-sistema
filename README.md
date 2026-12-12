# Sistema de Gestão de Estágios FACSI

Projeto desenvolvido em Java para a disciplina de Programação II, com o objetivo de representar e organizar as principais etapas do processo de estágio da FACSI.

A branch `main` corresponde à versão estável do projeto, com foco em modelagem orientada a objetos, regras de negócio, interação pelo terminal e testes automatizados.

## Objetivo

O sistema representa o fluxo de um estágio desde sua formalização até o encerramento, permitindo trabalhar com informações relacionadas a aluno, concedente, documentos, frequência, carga horária, relatório final e avaliação.

## Estrutura do sistema

A classe `Estagio` concentra o fluxo principal do sistema e se relaciona com as demais classes do domínio.

Entre as principais classes estão:

- `Pessoa`
- `Aluno`
- `Professor`
- `Profissional`
- `Estagio`
- `Concedente`
- `Convenio`
- `Vaga`
- `Candidatura`
- `TermoCompromisso`
- `PlanoAtividades`
- `ApoliceSeguro`
- `RegistroFrequencia`
- `RelatorioFinal`
- `AvaliacaoEstagio`

`Pessoa` é uma classe abstrata utilizada como base para `Aluno`, `Professor` e `Profissional`.

As principais validações do domínio são organizadas nas classes:

- `ValidadorEstagio`
- `ValidadorCargaHoraria`

## Fluxo principal do estágio

```text
EM_FORMALIZACAO
       ↓
     ATIVO
       ↓
   ENCERRADO
```

O estágio também pode assumir o status `CANCELADO`.

## Principais regras de negócio

- O estágio precisa atender às condições necessárias antes de ser iniciado.
- Somente estágio ativo pode receber registros de frequência.
- Os registros precisam possuir data válida e quantidade de horas maior que zero.
- São verificados os limites de carga horária diária e semanal.
- Estágios externos possuem validações relacionadas ao convênio.
- Estágio não obrigatório possui regras relacionadas à remuneração e auxílio-transporte.
- O encerramento depende do atendimento das regras previstas pelo sistema.
- O status do estágio é controlado pelo próprio domínio.

## Casos de uso principais

### UC01 — Iniciar estágio

Permite iniciar um estágio que esteja em formalização e atenda às condições necessárias.

Fluxo resumido:

1. O usuário seleciona o estágio.
2. O sistema verifica as condições para início.
3. Se as regras forem atendidas, o estágio é iniciado.
4. O status passa para `ATIVO`.

Caso alguma condição não seja atendida, o estágio permanece sem alteração.

### UC02 — Registrar frequência

Permite registrar a data, a quantidade de horas e a atividade realizada durante o estágio.

Fluxo resumido:

1. O usuário seleciona um estágio ativo.
2. Informa a data.
3. Informa a quantidade de horas.
4. Informa a atividade realizada.
5. O sistema valida os dados.
6. O registro é associado ao estágio.

Registros com estágio inativo, data inválida ou quantidade de horas inválida não são aceitos.

### UC03 — Encerrar estágio

Permite finalizar formalmente o estágio após o atendimento das condições necessárias.

Fluxo resumido:

1. O usuário seleciona o estágio.
2. Informa a data real de término.
3. O sistema verifica a data e as regras de encerramento.
4. Se as condições forem atendidas, o estágio é encerrado.
5. O status passa para `ENCERRADO`.

Caso existam pendências ou dados incompatíveis, o encerramento não é realizado.

## Diagramas

### Diagrama de classes

O diagrama apresenta as principais classes do sistema, suas relações, heranças e multiplicidades.

![Diagrama de classes](docs/diagramas/diagrama_de_classes.png)

Arquivo editável:

`docs/diagramas/diagrama_de_classes.drawio`

### Diagrama de casos de uso

O diagrama de casos de uso apresenta os três principais fluxos do sistema:

- UC01 — Iniciar estágio
- UC02 — Registrar frequência
- UC03 — Encerrar estágio

> O arquivo do diagrama de casos de uso poderá ser adicionado à pasta `docs/diagramas`.

## Testes automatizados

A versão estável possui **73 testes automatizados**, utilizando JUnit.

Para executar:

```bash
mvn clean test
```

Resultado esperado:

```text
Tests run: 73, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Tecnologias utilizadas

- Java
- Maven
- JUnit
- Git
- GitHub

## Como executar

Compile o projeto:

```bash
mvn compile
```

Execute os testes:

```bash
mvn clean test
```

## Organização das branches

A branch `main` representa a versão estável do projeto.

A branch:

```text
evolucao/spring-boot
```

contém uma evolução experimental utilizando Spring Boot, API REST, JPA/Hibernate, banco H2, CRUD de alunos e testes da API.

Essa evolução foi mantida separada para preservar a versão principal alinhada ao escopo da disciplina.