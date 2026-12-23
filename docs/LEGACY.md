1# Legado da aplicação de terminal

## Comandos

Na raiz do projeto:

- Windows: `.\mvnw.cmd -B test`
- Linux/macOS: `./mvnw -B test`
- Executar o terminal: `.\mvnw.cmd -B exec:java "-Dexec.mainClass=Main"`
- Empacotar: `.\mvnw.cmd -B package`

## Comandos do terminal

O ponto de entrada `Main` inicia `MenuPrincipal`.

- `1` abre o cadastro:
  - `1` cadastra livro;
  - `2` cadastra filme;
  - `3` cadastra série.
- `2` abre a busca por tipo e critérios.
- `3` abre filtros por gênero e ordenação por avaliação.
- `0` encerra a aplicação.

Os dados locais são lidos e gravados no diretório de execução. O arquivo padrão é `midias_app_data.json`, mas o repositório `MidiaRepositoryGson` aceita um caminho explícito.

## Persistência JSON atual

`MidiaRepositoryGson` usa Gson para converter `AllMidiasContainer` em JSON com listas separadas:

- `livros`: objetos `Livro`;
- `filmes`: objetos `Filme`;
- `series`: objetos `Serie`.

`AllMidiasContainer` combina as três listas na carga. `LocalDateAdapter` usa o formato ISO `YYYY-MM-DD` para `LocalDate`.

No formato atual, `Midia` reúne o estado pessoal legado:

- `consumido`: indica que a obra foi consumida;
- `avaliacao`: inteiro entre 1 e 5;
- `review`: texto opcional;
- `dataConsumido`: data da operação.

O arquivo não possui usuário proprietário. Séries mantêm temporadas no legado, com avaliação e resenha por temporada.

O domínio novo (`domain.Registro`) exige UUID de usuário para criar ou alterar um registro. O terminal legado continua operando localmente sem `usuarioId`; essa ausência pertence somente ao modo legado e não deve ser tratada como autorização para escrita no domínio novo. Não há adaptador entre `model.Serie`/`model.Temporada` e as classes novas neste passo. Se um adaptador for criado depois, uma avaliação inteira legada de 1 a 5 pode ser convertida diretamente para `BigDecimal` (por exemplo, `4` para `4.0`), sem perda do valor; notas fracionárias por temporada não existem no JSON legado.

Não alterar `midias_app_data.json` de forma destrutiva. A implementação atual usa arquivo temporário e movimento atômico em `FileUtil`, quando suportado pelo sistema de arquivos.

## Comportamentos caracterizados

### B01

- Cadastro de livro, filme e série pela fachada `MidiaController`.
- Falha de persistência remove o novo item da lista em memória e não informa sucesso.
- Cadastro nulo não chama o repositório.
- Busca por título, autor, diretor, ator, gênero, ano e ISBN conforme o tipo.
- Filtro por gênero é case-insensitive e ordenado pelo título.
- Ordenação por melhor/pior avaliação exclui itens sem avaliação.
- Séries usam a média das avaliações das temporadas para ordenação.
- JSON salvo pode ser recarregado pelo mesmo repositório.
- JSON corrompido gera erro e preserva o arquivo original.
- `LocalDate` é gravado e lido no formato ISO no caminho de persistência válido.
- Arquivo temporário evita sobrescrita parcial em operações bem-sucedidas.
