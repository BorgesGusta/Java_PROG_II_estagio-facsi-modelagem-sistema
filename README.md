
# Sistema de Gestão de Estágios FACSI

Projeto desenvolvido em Java para a disciplina de Programação II, com o objetivo de representar e organizar as principais etapas do processo de estágio da FACSI.

O projeto tem como foco a modelagem orientada a objetos, a aplicação de regras de negócio, a interação pelo terminal e os testes automatizados.

## Objetivo

Representar o fluxo de um estágio desde sua formalização até o encerramento, considerando alunos, concedentes, documentos, supervisão, frequência, carga horária, relatório final e avaliação.

O sistema também permite representar alunos vinculados a mais de um estágio e verificar a carga horária acumulada em estágios simultâneos.

## Estrutura do sistema

A classe `Estagio` concentra o fluxo principal do sistema e se relaciona com as demais classes do domínio.

Principais classes:

- Pessoa
- Aluno
- Professor
- Profissional
- Estagio
- Concedente
- Convenio
- Vaga
- Candidatura
- TermoCompromisso
- PlanoAtividades
- ApoliceSeguro
- RegistroFrequencia
- RelatorioFinal
- AvaliacaoEstagio

A classe `Pessoa` é abstrata e serve como base para as classes `Aluno`, `Professor` e `Profissional`.

Um aluno pode possuir vários estágios, enquanto cada estágio está associado a um aluno. Essa associação é mantida nos dois sentidos.

O âmbito do estágio, interno ou externo, é definido pela concedente.

Cada profissional está vinculado a uma concedente, permitindo verificar a compatibilidade entre o supervisor e a instituição responsável pelo estágio.

As principais validações são organizadas nas classes:

- `ValidadorEstagio`
- `ValidadorCargaHoraria`

## Organização do código

```text
src/
├── main/java/br/edu/unifesspa/facsi/estagio/
│   ├── model/
│   ├── enums/
│   ├── regras/
│   ├── Main.java
│   ├── Menu.java
│   ├── MenuEstagio.java
│   └── DadosExemplo.java
└── test/java/br/edu/unifesspa/facsi/estagio/

docs/
└── diagramas/
```

- `model`: classes que representam as entidades do domínio.
- `enums`: valores predefinidos utilizados na modelagem.
- `regras`: classes responsáveis pelas validações.
- `Main`: ponto de entrada do programa.
- `Menu` e `MenuEstagio`: interação com o usuário pelo terminal.
- `DadosExemplo`: criação de dados e cenários de demonstração.

## Fluxo principal do estágio

```text
EM_FORMALIZACAO
       ↓
     ATIVO
       ↓
   ENCERRADO
```

O status é controlado pelos métodos da classe `Estagio`, de acordo com as regras de negócio.

O enum também possui o valor `CANCELADO`, mas o fluxo de cancelamento não foi implementado nesta versão.

## Principais regras de negócio

- O estágio deve atender às condições necessárias antes de ser iniciado.
- Somente estágios ativos podem receber registros de frequência.
- Os registros devem possuir data válida e quantidade de horas maior que zero.
- A carga mínima do estágio obrigatório é de 170 horas, conforme a regra implementada.
- São verificados os limites de 6 horas diárias e 30 horas semanais.
- A carga horária acumulada de estágios simultâneos pode ser verificada por aluno.
- Estágios externos possuem validações relacionadas ao convênio.
- Estágios não obrigatórios possuem regras relacionadas à remuneração e ao auxílio-transporte.
- O supervisor profissional deve pertencer à concedente do estágio.
- Na modelagem adotada, professores podem supervisionar estágios internos.
- O encerramento depende do atendimento das regras previstas pelo sistema.

## Casos de uso principais

### UC01 - Iniciar estágio

Permite iniciar um estágio que esteja em formalização.

1. O usuário seleciona o estágio.
2. O sistema verifica as condições para início.
3. Se as regras forem atendidas, o status passa para `ATIVO`.

Caso alguma condição não seja atendida, o estágio permanece sem alteração.

### UC02 - Registrar frequência

Permite registrar a data, a quantidade de horas e a atividade realizada.

1. O usuário seleciona um estágio ativo.
2. Informa a data da atividade.
3. Informa a quantidade de horas.
4. Informa a descrição da atividade.
5. O sistema valida os dados e associa o registro ao estágio.

Registros com estágio inativo, data inválida ou quantidade de horas inválida não são aceitos.

Registros que ultrapassam os limites de carga horária podem ser armazenados, mas a irregularidade é identificada pelo sistema.

### UC03 - Encerrar estágio

Permite finalizar o estágio após o atendimento das condições necessárias.

1. O usuário seleciona o estágio.
2. Informa a data real de término.
3. O sistema verifica a data e as regras de encerramento.
4. Se as condições forem atendidas, o status passa para `ENCERRADO`.

Caso existam pendências ou irregularidades individuais de carga horária, o encerramento não é realizado.

## Estágios simultâneos

O sistema permite associar mais de um estágio ao mesmo aluno.

A demonstração disponível no menu principal utiliza dois estágios:

| Estágio | Modalidade | Horas no dia |
| --- | --- | --- |
| 1 | Obrigatório | 4h |
| 2 | Não obrigatório | 3h |
| Total | | 7h |

Embora os dois estágios respeitem individualmente o limite diário, a soma ultrapassa as 6 horas permitidas pela regra implementada.

A classe `ValidadorCargaHoraria` permite identificar essa irregularidade considerando os estágios do aluno.

A validação acumulada é demonstrada separadamente e não bloqueia automaticamente todos os registros de frequência.

## Diagrama de classes

O diagrama apresenta as principais classes do domínio, seus atributos, operações, associações, heranças e multiplicidades.

Alguns atributos, operações e relacionamentos foram omitidos na visão geral para facilitar a leitura.

![Diagrama de classes](docs/diagramas/diagrama_de_classes.png)

Arquivo editável:

`docs/diagramas/diagrama_de_classes.drawio`

## Testes automatizados

O projeto possui 90 testes automatizados utilizando JUnit.

Para executar:

```bash
mvn clean test
```

Distribuição dos testes:

| Classe de teste | Quantidade |
| --- | ---: |
| EstagioTest | 32 |
| ValidadorEstagioTest | 42 |
| ValidadorCargaHorariaTest | 9 |
| DadosExemploTest | 4 |
| MenuEstagioTest | 2 |
| MenuTest | 1 |
| Total | 90 |

Resultado da última validação:

```text
Tests run: 90, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Tecnologias utilizadas

- Java
- Maven
- JUnit
- Git
- GitHub

## Como executar

Requisitos:

- JDK 17 ou superior
- Maven

Compile o projeto:

```bash
mvn compile
```

Execute o programa:

```bash
java -cp target/classes br.edu.unifesspa.facsi.estagio.Main
```

Menu principal:

```text
1 - Estágios
2 - Demonstrar estágios simultâneos
3 - Informações do projeto
0 - Sair
```

O sistema utiliza dados fictícios para demonstrar as funcionalidades.

## Escopo do projeto

Esta versão possui finalidade acadêmica e utiliza objetos armazenados em memória durante a execução.

Não possui banco de dados, autenticação de usuários ou interface gráfica.

## Organização das branches

A branch `main` representa a versão estável do projeto.

A branch `evolucao/spring-boot` contém uma evolução experimental utilizando Spring Boot, API REST, JPA/Hibernate, banco H2, CRUD de alunos e testes da API.

Essa evolução foi mantida separada para preservar a versão principal alinhada ao escopo da disciplina.
