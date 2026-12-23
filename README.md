# Diário Cultural Brasileiro

Projeto acadêmico em evolução. A aplicação entregue é um programa Java de terminal legado, acompanhado por um domínio novo em `src/main/java/domain/`, ainda não integrado ao terminal. O conversor de compatibilidade com o JSON legado está em `src/main/java/domain/legacy/`.

“Diário Cultural Brasileiro” é um nome de trabalho; o nome definitivo do produto ainda não foi escolhido.

## Estado atual

- Java 21 e Maven.
- Modelos de livro, filme, série e temporada, com menus de terminal.
- Persistência local em JSON usando Gson.
- Testes automatizados com JUnit 5.
- A suíte atual contém 113 testes (revisão de 2026-12-23).

## Executar e testar a versão atual

Requer JDK 21. A partir da raiz do repositório:

```powershell
.\mvnw.cmd -B test
.\mvnw.cmd -B -q compile
```

Linux/macOS:

```sh
./mvnw -B test
./mvnw -B -q compile
```

Ainda não existem API REST, persistência PostgreSQL, frontend React, autenticação ou catálogo carregado. O produto web descrito nos documentos é planejamento, não funcionalidade entregue. O aplicativo de terminal lê e grava dados localmente no diretório de execução. Faça cópia de segurança dos dados locais antes de qualquer migração ou limpeza.

## Documentação do produto planejado

- [PRD: visão, objetivos, escopo e decisões abertas](docs/PRD.md)
- [MVP: limites e critérios de aceite](docs/MVP.md)
- [Backlog: prioridades, dependências e evolução](docs/BACKLOG.md)

Os documentos são planejamento, não afirmação de que os itens já foram entregues. O alvo proposto é Java com API REST, PostgreSQL e React + Tailwind CSS; a implementação deve ocorrer incrementalmente e preservar os comportamentos validados da versão atual.

## Pendências abertas

1. Visibilidade pública de `UserRecord.legacyWithoutOwner(...)`: a factory que cria registros sem proprietário é pública porque o conversor está em outro pacote. Dívida de encapsulamento; alternativa é mover o conversor para `domain`.
2. Associação de registros legados sem proprietário a contas: decisão de produto ainda não tomada.
3. Renomear de forma definitiva as classes legadas de domínio (`Movie`, `Series`, `Media`) em etapa própria, se desejado.

## Autor

Desenvolvido por **Joao Victor da Costa Cerqueira** — [@VictorC0sta](https://github.com/VictorC0sta)
