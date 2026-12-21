# PBL do 3º semestre de Engenharia da Computação - UEFS

> Repositório dedicado ao desenvolvimento de atividades e projetos baseados na metodologia **PBL (Problem-Based Learning)** utilizando a linguagem de programação **Java**.

---

## 📋 Sumário

- [Sobre o Projeto](#sobre-o-projeto)
- [Estrutura do Repositório](#estrutura-do-repositório)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Pré-requisitos](#pré-requisitos)
- [Como Executar](#como-executar)
- [Autor](#autor)

---

## Sobre o Projeto

Este repositório reúne os projetos desenvolvidos no contexto da metodologia **Problem-Based Learning (PBL)**, uma abordagem pedagógica ativa em que os alunos aprendem por meio da resolução de problemas reais e contextualizados. Cada pasta representa um problema distinto, contendo a solução implementada em Java.

O objetivo central é consolidar os conceitos de programação orientada a objetos, estruturas de dados e boas práticas de desenvolvimento de software por meio de desafios práticos.

---

## Estrutura do Repositório

```
src/
├── main/java/      # Código da aplicação
└── test/java/      # Testes automatizados
```

O projeto usa Maven para build e gerenciamento de dependências.

---

## Tecnologias Utilizadas

| Tecnologia | Versão Recomendada |
|---|---|
| Java (JDK) | 21 |
| IDE | IntelliJ IDEA / Eclipse / VS Code |
| Build Tool | Maven |

---

## Pré-requisitos

Antes de executar qualquer projeto, certifique-se de ter instalado:

- [Java JDK 21](https://www.oracle.com/java/technologies/javase-downloads.html)
- [Maven](https://maven.apache.org/install.html)
- Uma IDE de sua preferência (IntelliJ IDEA, Eclipse ou VS Code com extensão Java)

---

## Como Executar

1. **Clone o repositório:**

```bash
git clone https://github.com/VictorC0sta/pblJava.git
```

2. **Acesse a pasta do problema desejado:**

```bash
cd pblJava/pbl01
```

3. **Compile, teste e execute pela pasta do projeto:**

```bash
mvn -B -q test
mvn -B -q package
mvn -B -q exec:java -Dexec.mainClass=Main
```

---

## Autor

Desenvolvido por **Joao Victor da Costa Cerqueira**

- GitHub: [@VictorC0sta](https://github.com/VictorC0sta)

---

*Este projeto está em desenvolvimento ativo. Novas soluções serão adicionadas conforme o andamento das atividades.*
