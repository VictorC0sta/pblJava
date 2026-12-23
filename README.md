# Diário Cultural Brasileiro

Projeto acadêmico em evolução: a aplicação existente é um programa Java de terminal para cadastrar e consultar livros, filmes e séries. O produto web descrito nos documentos ainda é uma proposta; API REST, PostgreSQL e frontend React + Tailwind CSS não estão implementados neste repositório.

“Diário Cultural Brasileiro” é um nome de trabalho; o nome definitivo do produto ainda não foi escolhido.

## Estado atual

- Java 21 e Maven.
- Modelos de livro, filme, série e temporada, com menus de terminal.
- Persistência local em JSON usando Gson.
- Testes automatizados com JUnit 5.
- GitHub Actions executa `mvn test` no backend.

## Executar e testar a versão atual

Requer JDK 21. A partir da raiz do repositório:

```powershell
.\mvnw.cmd -B test
.\mvnw.cmd -B package
.\mvnw.cmd -B exec:java "-Dexec.mainClass=Main"
```

O aplicativo de terminal lê/grava dados localmente no diretório de execução. Faça cópia de segurança dos dados locais antes de qualquer migração ou limpeza.

## Documentação do produto planejado

- [PRD: visão, objetivos, escopo e decisões abertas](docs/PRD.md)
- [MVP: limites e critérios de aceite](docs/MVP.md)
- [Backlog: prioridades, dependências e evolução](docs/BACKLOG.md)

Os documentos são planejamento, não afirmação de que os itens já foram entregues. O alvo proposto é Java com API REST, PostgreSQL e React + Tailwind CSS; a implementação deve ocorrer incrementalmente e preservar os comportamentos validados da versão atual.

## Autor

Desenvolvido por **Joao Victor da Costa Cerqueira** — [@VictorC0sta](https://github.com/VictorC0sta)
